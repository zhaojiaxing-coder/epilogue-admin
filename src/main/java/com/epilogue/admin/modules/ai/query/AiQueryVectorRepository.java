package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.constant.AiCacheLevel;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pgvector.PGvector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

/**
 * AI 查询向量仓储 — 基于 PostgreSQL + pgvector 的语义相似度搜索。
 *
 * @author epilogue
 */
@Repository
public class AiQueryVectorRepository {

    private static final Logger log = LoggerFactory.getLogger(AiQueryVectorRepository.class);

    private final JdbcTemplate pgJdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.nl2sql.cache.semantic-threshold:0.85}")
    private double similarityThreshold;

    @Value("${ai.nl2sql.cache.semantic-topk:3}")
    private int topK;

    public AiQueryVectorRepository(@Qualifier("pgVectorJdbcTemplate") JdbcTemplate pgJdbcTemplate,
                                   ObjectMapper objectMapper) {
        this.pgJdbcTemplate = pgJdbcTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 查找语义相似的缓存结果
     * @param queryEmbedding 查询向量
     * @return 相似度最高的缓存结果
     */
    public Optional<AiQueryResult> findSimilar(List<Double> queryEmbedding) {
        PGvector vector = new PGvector(queryEmbedding);

        try {
            List<AiQueryResult> results = pgJdbcTemplate.query(
                    "SELECT question_text, sql_text, result_json, chart_type, " +
                    "1 - (embedding <=> ?) AS similarity " +
                    "FROM ai_query_embedding " +
                    "WHERE 1 - (embedding <=> ?) > ? " +
                    "ORDER BY embedding <=> ? " +
                    "LIMIT ?",
                    ps -> {
                        ps.setObject(1, vector);
                        ps.setObject(2, vector);
                        ps.setDouble(3, similarityThreshold);
                        ps.setObject(4, vector);
                        ps.setInt(5, topK);
                    },
                    (rs, rowNum) -> mapToResult(rs)
            );

            if (!results.isEmpty()) {
                AiQueryResult best = results.get(0);
                log.info("语义相似度缓存命中: similarity={}", best.getCacheLevel());
                return Optional.of(best);
            }
        } catch (Exception e) {
            log.warn("pgvector 语义搜索失败，降级跳过: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * 保存向量和查询结果
     */
    public void save(String questionHash, String questionText, List<Double> embedding, AiQueryResult result) {
        PGvector vector = new PGvector(embedding);

        try {
            String resultJson = objectMapper.writeValueAsString(result);
            pgJdbcTemplate.update(
                    "INSERT INTO ai_query_embedding (question_hash, question_text, embedding, sql_text, result_json, chart_type, cache_level) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (question_hash) DO UPDATE SET " +
                    "embedding = EXCLUDED.embedding, result_json = EXCLUDED.result_json, created_at = CURRENT_TIMESTAMP",
                    questionHash, questionText, vector,
                    result.getGeneratedSql(), resultJson,
                    result.getChartType(), AiCacheLevel.SEMANTIC.code()
            );
            log.debug("向量缓存已保存: hash={}", questionHash);
        } catch (Exception e) {
            log.warn("pgvector 缓存保存失败: {}", e.getMessage());
        }
    }

    private AiQueryResult mapToResult(ResultSet rs) {
        try {
            AiQueryResult result = new AiQueryResult();
            result.setQuestion(rs.getString("question_text"));
            result.setGeneratedSql(rs.getString("sql_text"));
            result.setChartType(rs.getString("chart_type"));
            result.setCacheLevel(AiCacheLevel.SEMANTIC.code());

            String resultJson = rs.getString("result_json");
            if (resultJson != null) {
                AiQueryResult cached = objectMapper.readValue(resultJson, AiQueryResult.class);
                result.setRows(cached.getRows());
                result.setColumns(cached.getColumns());
                result.setSummary(cached.getSummary());
                result.setInsights(cached.getInsights());
                result.setSuggestions(cached.getSuggestions());
                result.setConfidence(cached.getConfidence());
                result.setIntent(cached.getIntent());
                result.setAgentPlan(cached.getAgentPlan());
                result.setToolCalls(cached.getToolCalls());
            }
            return result;
        } catch (Exception e) {
            log.warn("pgvector 结果映射失败: {}", e.getMessage());
            return null;
        }
    }
}
