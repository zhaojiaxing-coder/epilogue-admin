package com.epilogue.admin.context.ai.infrastructure.cache;

import com.epilogue.admin.context.ai.domain.model.AiQueryResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * pgvector 向量缓存仓储 — 基于 PostgreSQL + pgvector 的语义相似度搜索
 *
 * @author epilogue
 */
@Slf4j
@Repository
public class VectorCacheRepository {

    private final JdbcTemplate pgJdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.nl2sql.cache.semantic-threshold:0.85}")
    private double similarityThreshold;

    @Value("${ai.nl2sql.cache.semantic-topk:3}")
    private int topK;

    public VectorCacheRepository(@Qualifier("pgVectorJdbcTemplate") JdbcTemplate pgJdbcTemplate,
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
        String vectorStr = queryEmbedding.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));

        try {
            List<AiQueryResult> results = pgJdbcTemplate.query(
                    "SELECT question_text, sql_text, result_json, chart_type, " +
                    "1 - (embedding <=> ?::vector) AS similarity " +
                    "FROM ai_query_embedding " +
                    "WHERE 1 - (embedding <=> ?::vector) > ? " +
                    "ORDER BY embedding <=> ?::vector " +
                    "LIMIT ?",
                    ps -> {
                        ps.setString(1, vectorStr);
                        ps.setString(2, vectorStr);
                        ps.setDouble(3, similarityThreshold);
                        ps.setString(4, vectorStr);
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
        String vectorStr = embedding.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "[", "]"));

        try {
            String resultJson = objectMapper.writeValueAsString(result);
            pgJdbcTemplate.update(
                    "INSERT INTO ai_query_embedding (question_hash, question_text, embedding, sql_text, result_json, chart_type, cache_level) " +
                    "VALUES (?, ?, ?::vector, ?, ?, ?, ?) " +
                    "ON CONFLICT (question_hash) DO UPDATE SET " +
                    "embedding = EXCLUDED.embedding, result_json = EXCLUDED.result_json, created_at = CURRENT_TIMESTAMP",
                    questionHash, questionText, vectorStr,
                    result.getGeneratedSql(), resultJson,
                    result.getChartType(), "SEMANTIC"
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
            result.setCacheLevel("SEMANTIC");

            String resultJson = rs.getString("result_json");
            if (resultJson != null) {
                AiQueryResult cached = objectMapper.readValue(resultJson, AiQueryResult.class);
                result.setRows(cached.getRows());
                result.setColumns(cached.getColumns());
            }
            return result;
        } catch (Exception e) {
            log.warn("pgvector 结果映射失败: {}", e.getMessage());
            return null;
        }
    }
}
