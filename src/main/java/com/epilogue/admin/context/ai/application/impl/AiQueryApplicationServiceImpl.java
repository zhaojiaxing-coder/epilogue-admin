package com.epilogue.admin.context.ai.application.impl;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.ai.application.AiQueryApplicationService;
import com.epilogue.admin.context.ai.application.command.Nl2SqlCommand;
import com.epilogue.admin.context.ai.domain.model.AiQueryResult;
import com.epilogue.admin.context.ai.domain.repository.AiQueryCacheRepository;
import com.epilogue.admin.context.ai.domain.service.SqlSafetyValidator;
import com.epilogue.admin.context.ai.infrastructure.ChartTypeDetector;
import com.epilogue.admin.context.ai.infrastructure.SchemaContextProvider;
import com.epilogue.admin.context.ai.infrastructure.cache.AiQueryCacheRepositoryImpl;
import com.epilogue.admin.context.ai.infrastructure.client.DeepSeekClient;
import com.epilogue.admin.context.ai.infrastructure.metrics.AiMetricsService;
import com.epilogue.admin.context.ai.infrastructure.persistence.AiQueryHistoryPO;
import com.epilogue.admin.context.ai.infrastructure.persistence.mapper.AiQueryHistoryPOMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * AI 查询应用服务实现 — 三层缓存策略
 *
 * @author epilogue
 */
@Slf4j
@Service
public class AiQueryApplicationServiceImpl implements AiQueryApplicationService {

    private final DeepSeekClient deepSeekClient;
    private final AiQueryCacheRepository cacheRepository;
    private final AiQueryCacheRepositoryImpl cacheRepositoryImpl;
    private final SqlSafetyValidator sqlSafetyValidator;
    private final SchemaContextProvider schemaContextProvider;
    private final ChartTypeDetector chartTypeDetector;
    private final AiQueryHistoryPOMapper historyMapper;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate readOnlyJdbcTemplate;
    private final AiMetricsService metricsService;

    @Value("${ai.nl2sql.cache.max-results:500}")
    private int maxResults;

    public AiQueryApplicationServiceImpl(DeepSeekClient deepSeekClient,
                                          AiQueryCacheRepository cacheRepository,
                                          AiQueryCacheRepositoryImpl cacheRepositoryImpl,
                                          SqlSafetyValidator sqlSafetyValidator,
                                          SchemaContextProvider schemaContextProvider,
                                          ChartTypeDetector chartTypeDetector,
                                          AiQueryHistoryPOMapper historyMapper,
                                          ObjectMapper objectMapper,
                                          @Qualifier("readOnlyJdbcTemplate") JdbcTemplate readOnlyJdbcTemplate,
                                          AiMetricsService metricsService) {
        this.deepSeekClient = deepSeekClient;
        this.cacheRepository = cacheRepository;
        this.cacheRepositoryImpl = cacheRepositoryImpl;
        this.sqlSafetyValidator = sqlSafetyValidator;
        this.schemaContextProvider = schemaContextProvider;
        this.chartTypeDetector = chartTypeDetector;
        this.historyMapper = historyMapper;
        this.objectMapper = objectMapper;
        this.readOnlyJdbcTemplate = readOnlyJdbcTemplate;
        this.metricsService = metricsService;
    }

    @Override
    public AiQueryResult query(Nl2SqlCommand command) {
        long startTime = System.currentTimeMillis();
        String question = command.getQuestion().trim();
        String questionHash = AiQueryCacheRepositoryImpl.sha256(question);

        // === 第 1 层：精确匹配缓存 ===
        Optional<AiQueryResult> exactHit = cacheRepository.findByExactMatch(questionHash);
        if (exactHit.isPresent()) {
            AiQueryResult result = exactHit.get();
            result.setCacheLevel("EXACT");
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            metricsService.recordCacheHit("EXACT");
            return result;
        }

        // === 第 2 层：语义相似度缓存 ===
        Optional<AiQueryResult> semanticHit = cacheRepository.findBySemanticSimilarity(question);
        if (semanticHit.isPresent()) {
            AiQueryResult result = semanticHit.get();
            result.setCacheLevel("SEMANTIC");
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            metricsService.recordCacheHit("SEMANTIC");
            return result;
        }

        // === 第 3 层：LLM 实时生成 ===
        metricsService.recordCacheMiss();
        String schemaContext = schemaContextProvider.getSchemaContext();
        String sql = deepSeekClient.generateSql(question, schemaContext);

        // SQL 安全校验
        if (!sqlSafetyValidator.validate(sql)) {
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "生成的 SQL 不安全，已被拦截");
        }

        // 强制追加 LIMIT（防止 LLM 不听话）
        sql = ensureLimit(sql);

        // 执行 SQL（使用只读数据源）
        List<Map<String, Object>> rows;
        List<String> columns;
        try {
            rows = readOnlyJdbcTemplate.queryForList(sql);
            if (rows.size() > maxResults) {
                rows = rows.subList(0, maxResults);
            }
            columns = rows.isEmpty() ? List.of() : new ArrayList<>(rows.get(0).keySet());
        } catch (Exception e) {
            log.error("SQL 执行失败: {}", sql, e);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "查询执行失败: " + e.getMessage());
        }

        // 推断图表类型
        String chartType = chartTypeDetector.detect(sql);

        // 构建结果
        AiQueryResult result = AiQueryResult.of(
                question, sql, rows, columns, chartType, "LLM",
                System.currentTimeMillis() - startTime);

        // 缓存结果（精确匹配 + 语义相似度两层）
        cacheRepository.save(questionHash, result, "EXACT");
        String normalizedHash = AiQueryCacheRepositoryImpl.sha256(
                question.toLowerCase().replaceAll("\\s+", " ").trim());
        cacheRepository.save(normalizedHash, result, "SEMANTIC");

        // 保存 pgvector 向量（异步写入，失败不影响主流程）
        cacheRepositoryImpl.saveEmbedding(questionHash, question, result);

        // 保存查询历史
        saveHistory(question, sql, rows, chartType, "LLM");

        return result;
    }

    /**
     * 确保 SQL 包含 LIMIT 子句，防止全表扫描
     */
    private String ensureLimit(String sql) {
        String upper = sql.toUpperCase().trim();
        if (!upper.matches(".*\\bLIMIT\\s+\\d+.*")) {
            return sql + " LIMIT " + maxResults;
        }
        return sql;
    }

    private void saveHistory(String question, String sql, List<Map<String, Object>> rows, String chartType, String cacheLevel) {
        try {
            // 裁剪结果：只保存前 20 行
            List<Map<String, Object>> trimmedRows = rows.size() > 20
                    ? rows.subList(0, 20) : rows;

            AiQueryHistoryPO history = new AiQueryHistoryPO();
            history.setUserId(SecurityUtils.getUserId());
            history.setQueryText(question);
            history.setGeneratedSql(sql);
            history.setQueryResult(objectMapper.writeValueAsString(trimmedRows));
            history.setChartType(chartType);
            history.setCacheLevel(cacheLevel);
            historyMapper.insert(history);
        } catch (Exception e) {
            log.warn("保存 AI 查询历史失败: {}", e.getMessage());
        }
    }
}
