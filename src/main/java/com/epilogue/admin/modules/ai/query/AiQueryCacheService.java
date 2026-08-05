package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.provider.DeepSeekEmbeddingProvider;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.constant.AiCacheLevel;
import com.epilogue.admin.modules.ai.query.AiQueryVectorRepository;
import com.epilogue.admin.modules.ai.query.structure.IntentSkeletonExtractor;
import com.epilogue.admin.modules.ai.query.structure.QuerySkeleton;
import com.epilogue.admin.modules.ai.query.structure.SqlSkeletonExtractor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * AI 查询缓存服务 — Redis 精确匹配 + pgvector 语义相似度
 *
 * @author epilogue
 */
@Service
public class AiQueryCacheService {

    private static final Logger log = LoggerFactory.getLogger(AiQueryCacheService.class);

    private static final String CACHE_KEY_PREFIX = "ai:query:exact:";
    private static final String SEMANTIC_KEY_PREFIX = "ai:query:semantic:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final DeepSeekEmbeddingProvider embeddingProvider;
    private final AiQueryVectorRepository vectorRepository;
    private final IntentSkeletonExtractor intentSkeletonExtractor;
    private final SqlSkeletonExtractor sqlSkeletonExtractor;
    private final DualCriteriaMatcher dualCriteriaMatcher;

    @Value("${ai.nl2sql.cache.exact-ttl:3600}")
    private long exactTtl;

    @Value("${ai.nl2sql.cache.semantic-ttl:7200}")
    private long semanticTtl;

    @Value("${ai.nl2sql.cache.dual.enabled:true}")
    private boolean dualEnabled;

    @Value("${ai.nl2sql.cache.dual.theta1:0.80}")
    private double theta1;

    @Value("${ai.nl2sql.cache.dual.topk:5}")
    private int dualTopK;

    @Value("${ai.nl2sql.cache.dual.min-extract-confidence:0.5}")
    private double minExtractConfidence;

    @Value("${ai.nl2sql.cache.dual.fallback-theta1:0.90}")
    private double fallbackTheta1;

    public AiQueryCacheService(RedisTemplate<String, Object> redisTemplate,
                               ObjectMapper objectMapper,
                               DeepSeekEmbeddingProvider embeddingProvider,
                               AiQueryVectorRepository vectorRepository,
                               IntentSkeletonExtractor intentSkeletonExtractor,
                               SqlSkeletonExtractor sqlSkeletonExtractor,
                               DualCriteriaMatcher dualCriteriaMatcher) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.embeddingProvider = embeddingProvider;
        this.vectorRepository = vectorRepository;
        this.intentSkeletonExtractor = intentSkeletonExtractor;
        this.sqlSkeletonExtractor = sqlSkeletonExtractor;
        this.dualCriteriaMatcher = dualCriteriaMatcher;
    }

    public Optional<AiQueryResult> findByExactMatch(String questionHash) {
        String key = CACHE_KEY_PREFIX + questionHash;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            AiQueryResult result = objectMapper.convertValue(cached, AiQueryResult.class);
            log.info("精确匹配缓存命中: hash={}", questionHash);
            return Optional.of(result);
        }
        return Optional.empty();
    }

    public Optional<AiQueryResult> findBySemanticSimilarity(String question) {
        // 先查 Redis 语义层（快速路径）
        String normalizedHash = sha256(question.toLowerCase().replaceAll("\\s+", " ").trim());
        String key = SEMANTIC_KEY_PREFIX + normalizedHash;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            AiQueryResult result = objectMapper.convertValue(cached, AiQueryResult.class);
            log.info("语义相似度缓存命中(Redis): hash={}", normalizedHash);
            return Optional.of(result);
        }

        // 再查 pgvector 语义层（向量相似度 + 双判据结构校验）
        try {
            List<Double> embedding = embeddingProvider.embed(question);
            Optional<AiQueryResult> pgResult = dualEnabled
                    ? findByDualCriteria(question, embedding)
                    : vectorRepository.findSimilar(embedding);
            if (pgResult.isPresent()) {
                // 回填 Redis 语义层
                AiQueryResult result = pgResult.get();
                redisTemplate.opsForValue().set(key, result, semanticTtl, TimeUnit.SECONDS);
                return Optional.of(result);
            }
        } catch (Exception e) {
            log.warn("pgvector 语义搜索失败，降级跳过: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * 双判据语义缓存匹配：判据一 TopK 向量召回 + 判据二 SQL 结构一致性校验。
     *
     * <p>q 侧结构由本地词典抽取（零 LLM）；候选侧结构在写缓存时已预解析。
     * 抽取置信度过低时降级为仅判据一 + 保守阈值，宁可未命中也不误命中。</p>
     */
    private Optional<AiQueryResult> findByDualCriteria(String question, List<Double> embedding) {
        IntentSkeletonExtractor.Result extracted = intentSkeletonExtractor.extract(question);

        // 降级：结构抽取置信度过低 → 仅用判据一 + 保守阈值
        if (extracted.confidence() < minExtractConfidence) {
            List<AiQueryVectorRepository.Candidate> conservative =
                    vectorRepository.findTopKCandidates(embedding, fallbackTheta1, 1);
            if (!conservative.isEmpty()) {
                log.info("结构抽取置信度低({}),降级为仅判据一命中", extracted.confidence());
                return Optional.of(conservative.get(0).result());
            }
            return Optional.empty();
        }

        QuerySkeleton qSkeleton = extracted.skeleton();
        List<AiQueryVectorRepository.Candidate> candidates =
                vectorRepository.findTopKCandidates(embedding, theta1, dualTopK);

        for (AiQueryVectorRepository.Candidate cand : candidates) {
            QuerySkeleton candSkeleton = resolveCandidateSkeleton(cand);
            if (dualCriteriaMatcher.isHit(cand.similarity(), qSkeleton, candSkeleton)) {
                log.info("双判据命中: sim={}", cand.similarity());
                return Optional.of(cand.result());
            }
        }
        return Optional.empty();
    }

    /** 读取候选侧结构指纹；缺失（历史数据无预解析）时用其 SQL 现场解析兜底。 */
    private QuerySkeleton resolveCandidateSkeleton(AiQueryVectorRepository.Candidate cand) {
        if (cand.skeletonJson() != null && !cand.skeletonJson().isBlank()) {
            try {
                return objectMapper.readValue(cand.skeletonJson(), QuerySkeleton.class);
            } catch (Exception e) {
                log.warn("候选结构指纹反序列化失败,回退现场解析: {}", e.getMessage());
            }
        }
        String sql = cand.result() == null ? null : cand.result().getGeneratedSql();
        return sqlSkeletonExtractor.extract(sql);
    }

    public void save(String questionHash, AiQueryResult result, String cacheLevel) {
        String prefix = AiCacheLevel.SEMANTIC.code().equals(cacheLevel) ? SEMANTIC_KEY_PREFIX : CACHE_KEY_PREFIX;
        String key = prefix + questionHash;
        long ttl = AiCacheLevel.SEMANTIC.code().equals(cacheLevel) ? semanticTtl : exactTtl;
        redisTemplate.opsForValue().set(key, result, ttl, TimeUnit.SECONDS);
        log.info("缓存已保存: key={}, level={}, ttl={}s", key, cacheLevel, ttl);
    }

    /**
     * 保存语义向量到 pgvector（LLM 生成后调用）。
     * 同时用 JSqlParser 预解析 SQL 结构指纹存库，供后续双判据判定期直接读取（判定期不再解析）。
     */
    public void saveEmbedding(String questionHash, String question, AiQueryResult result) {
        try {
            List<Double> embedding = embeddingProvider.embed(question);
            String skeletonJson = null;
            try {
                QuerySkeleton skeleton = sqlSkeletonExtractor.extract(result.getGeneratedSql());
                skeletonJson = objectMapper.writeValueAsString(skeleton);
            } catch (Exception e) {
                log.warn("候选结构预解析失败,跳过结构指纹: {}", e.getMessage());
            }
            vectorRepository.save(questionHash, question, embedding, result, skeletonJson);
        } catch (Exception e) {
            log.warn("保存 pgvector 向量失败: {}", e.getMessage());
        }
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(input.hashCode());
        }
    }
}
