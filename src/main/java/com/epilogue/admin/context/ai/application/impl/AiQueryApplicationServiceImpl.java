package com.epilogue.admin.context.ai.application.impl;

import com.epilogue.admin.context.ai.application.AiQueryApplicationService;
import com.epilogue.admin.context.ai.application.command.Nl2SqlCommand;
import com.epilogue.admin.context.ai.domain.model.AiQueryResult;
import com.epilogue.admin.context.ai.domain.repository.AiQueryCacheRepository;
import com.epilogue.admin.context.ai.domain.service.SqlSafetyValidator;
import com.epilogue.admin.context.ai.infrastructure.ChartTypeDetector;
import com.epilogue.admin.context.ai.infrastructure.SchemaContextProvider;
import com.epilogue.admin.context.ai.infrastructure.cache.AiQueryCacheRepositoryImpl;
import com.epilogue.admin.context.ai.infrastructure.client.DeepSeekClient;
import com.epilogue.admin.context.ai.infrastructure.persistence.AiQueryHistoryPO;
import com.epilogue.admin.context.ai.infrastructure.persistence.mapper.AiQueryHistoryPOMapper;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.baomidou.mybatisplus.extension.toolkit.SqlRunner;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
    private final SqlSafetyValidator sqlSafetyValidator;
    private final SchemaContextProvider schemaContextProvider;
    private final ChartTypeDetector chartTypeDetector;
    private final AiQueryHistoryPOMapper historyMapper;
    private final ObjectMapper objectMapper;

    @Value("${ai.nl2sql.cache.max-results:500}")
    private int maxResults;

    public AiQueryApplicationServiceImpl(DeepSeekClient deepSeekClient,
                                          AiQueryCacheRepository cacheRepository,
                                          SqlSafetyValidator sqlSafetyValidator,
                                          SchemaContextProvider schemaContextProvider,
                                          ChartTypeDetector chartTypeDetector,
                                          AiQueryHistoryPOMapper historyMapper,
                                          ObjectMapper objectMapper) {
        this.deepSeekClient = deepSeekClient;
        this.cacheRepository = cacheRepository;
        this.sqlSafetyValidator = sqlSafetyValidator;
        this.schemaContextProvider = schemaContextProvider;
        this.chartTypeDetector = chartTypeDetector;
        this.historyMapper = historyMapper;
        this.objectMapper = objectMapper;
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
            return result;
        }

        // === 第 2 层：语义相似度缓存 ===
        Optional<AiQueryResult> semanticHit = cacheRepository.findBySemanticSimilarity(question);
        if (semanticHit.isPresent()) {
            AiQueryResult result = semanticHit.get();
            result.setCacheLevel("SEMANTIC");
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            return result;
        }

        // === 第 3 层：LLM 实时生成 ===
        String schemaContext = schemaContextProvider.getSchemaContext();
        String sql = deepSeekClient.generateSql(question, schemaContext);

        // SQL 安全校验
        if (!sqlSafetyValidator.validate(sql)) {
            throw new IllegalArgumentException("生成的 SQL 不安全，已被拦截");
        }

        // 执行 SQL（使用 MyBatis-Plus SqlRunner）
        List<Map<String, Object>> rows;
        List<String> columns;
        try {
            rows = SqlRunner.db().selectList(sql);
            if (rows.size() > maxResults) {
                rows = rows.subList(0, maxResults);
            }
            columns = rows.isEmpty() ? List.of() : new ArrayList<>(rows.get(0).keySet());
        } catch (Exception e) {
            log.error("SQL 执行失败: {}", sql, e);
            throw new RuntimeException("查询执行失败: " + e.getMessage(), e);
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

        // 保存查询历史
        saveHistory(question, sql, rows, chartType, "LLM");

        return result;
    }

    private void saveHistory(String question, String sql, List<Map<String, Object>> rows, String chartType, String cacheLevel) {
        try {
            AiQueryHistoryPO history = new AiQueryHistoryPO();
            history.setUserId(SecurityUtils.getUserId());
            history.setQueryText(question);
            history.setGeneratedSql(sql);
            history.setQueryResult(objectMapper.writeValueAsString(rows));
            history.setChartType(chartType);
            history.setCacheLevel(cacheLevel);
            historyMapper.insert(history);
        } catch (Exception e) {
            log.warn("保存 AI 查询历史失败: {}", e.getMessage());
        }
    }
}
