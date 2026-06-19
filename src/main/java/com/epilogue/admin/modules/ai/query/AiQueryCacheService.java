package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.provider.DeepSeekEmbeddingProvider;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.constant.AiCacheLevel;
import com.epilogue.admin.modules.ai.query.AiQueryVectorRepository;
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

    @Value("${ai.nl2sql.cache.exact-ttl:3600}")
    private long exactTtl;

    @Value("${ai.nl2sql.cache.semantic-ttl:7200}")
    private long semanticTtl;

    public AiQueryCacheService(RedisTemplate<String, Object> redisTemplate,
                               ObjectMapper objectMapper,
                               DeepSeekEmbeddingProvider embeddingProvider,
                               AiQueryVectorRepository vectorRepository) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.embeddingProvider = embeddingProvider;
        this.vectorRepository = vectorRepository;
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

        // 再查 pgvector 语义层（向量相似度）
        try {
            List<Double> embedding = embeddingProvider.embed(question);
            Optional<AiQueryResult> pgResult = vectorRepository.findSimilar(embedding);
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

    public void save(String questionHash, AiQueryResult result, String cacheLevel) {
        String prefix = AiCacheLevel.SEMANTIC.code().equals(cacheLevel) ? SEMANTIC_KEY_PREFIX : CACHE_KEY_PREFIX;
        String key = prefix + questionHash;
        long ttl = AiCacheLevel.SEMANTIC.code().equals(cacheLevel) ? semanticTtl : exactTtl;
        redisTemplate.opsForValue().set(key, result, ttl, TimeUnit.SECONDS);
        log.info("缓存已保存: key={}, level={}, ttl={}s", key, cacheLevel, ttl);
    }

    /**
     * 保存语义向量到 pgvector（LLM 生成后调用）
     */
    public void saveEmbedding(String questionHash, String question, AiQueryResult result) {
        try {
            List<Double> embedding = embeddingProvider.embed(question);
            vectorRepository.save(questionHash, question, embedding, result);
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
