package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.ai.constant.AiCacheLevel;
import com.epilogue.admin.modules.ai.constant.AiHistoryStatus;
import com.epilogue.admin.modules.ai.constant.AiPipelineStage;
import com.epilogue.admin.modules.ai.query.ChartTypeDetector;
import com.epilogue.admin.modules.ai.query.SchemaContextProvider;
import com.epilogue.admin.modules.ai.query.SqlSafetyValidator;
import com.epilogue.admin.modules.ai.query.AgentOrchestrator;
import com.epilogue.admin.modules.ai.query.AgentPlan;
import com.epilogue.admin.modules.ai.query.AgentRuntime;
import com.epilogue.admin.modules.ai.query.AiQueryCacheService;
import com.epilogue.admin.modules.ai.provider.DeepSeekProvider;
import com.epilogue.admin.modules.ai.query.IntentRecognizer;
import com.epilogue.admin.modules.ai.query.IntentResult;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;
import com.epilogue.admin.modules.ai.mapper.AiQueryHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiQueryHistory;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.service.AiQueryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * AI 查询服务实现 — 三层缓存策略
 *
 * @author epilogue
 */
@Service
public class AiQueryServiceImpl implements AiQueryService {

    private static final Logger log = LoggerFactory.getLogger(AiQueryServiceImpl.class);

    private static final int INSIGHT_SAMPLE_ROW_LIMIT = 20;
    private static final int HISTORY_RESULT_ROW_LIMIT = 20;
    private static final double DEFAULT_INSIGHT_CONFIDENCE = 0.6;
    private static final double FALLBACK_INSIGHT_CONFIDENCE = 0.55;

    private final DeepSeekProvider deepSeekProvider;
    private final AiQueryCacheService cacheService;
    private final SqlSafetyValidator sqlSafetyValidator;
    private final SchemaContextProvider schemaContextProvider;
    private final ChartTypeDetector chartTypeDetector;
    private final AiQueryHistoryMapper historyMapper;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate readOnlyJdbcTemplate;
    private final AiMetricsService metricsService;
    private final IntentRecognizer intentRecognizer;
    private final AgentOrchestrator agentOrchestrator;
    private final AgentRuntime agentRuntime;

    @Value("${ai.nl2sql.cache.max-results:500}")
    private int maxResults;

    public AiQueryServiceImpl(DeepSeekProvider deepSeekProvider,
                              AiQueryCacheService cacheService,
                              SqlSafetyValidator sqlSafetyValidator,
                              SchemaContextProvider schemaContextProvider,
                              ChartTypeDetector chartTypeDetector,
                              AiQueryHistoryMapper historyMapper,
                              ObjectMapper objectMapper,
                              @Qualifier("readOnlyJdbcTemplate") JdbcTemplate readOnlyJdbcTemplate,
                              AiMetricsService metricsService,
                              IntentRecognizer intentRecognizer,
                              AgentOrchestrator agentOrchestrator,
                              AgentRuntime agentRuntime) {
        this.deepSeekProvider = deepSeekProvider;
        this.cacheService = cacheService;
        this.sqlSafetyValidator = sqlSafetyValidator;
        this.schemaContextProvider = schemaContextProvider;
        this.chartTypeDetector = chartTypeDetector;
        this.historyMapper = historyMapper;
        this.objectMapper = objectMapper;
        this.readOnlyJdbcTemplate = readOnlyJdbcTemplate;
        this.metricsService = metricsService;
        this.intentRecognizer = intentRecognizer;
        this.agentOrchestrator = agentOrchestrator;
        this.agentRuntime = agentRuntime;
    }

    @Override
    public AiQueryResult query(String question) {
        return query(question, null);
    }

    @Override
    public AiQueryResult query(String question, ProgressListener progressListener) {
        long startTime = System.currentTimeMillis();
        String trimmedQuestion = question.trim();
        String questionHash = AiQueryCacheService.sha256(trimmedQuestion);
        List<ToolCallTrace> toolCalls = new ArrayList<>();

        emitProgress(progressListener, AiPipelineStage.UNDERSTAND, "正在识别用户意图", Map.of("question", trimmedQuestion));
        long toolStart = System.currentTimeMillis();
        IntentResult intent = intentRecognizer.recognize(trimmedQuestion);
        metricsService.recordIntent(intent.getIntentType(), intent.getConfidence());
        toolCalls.add(ToolCallTrace.success(
                "recognize_intent",
                "意图识别",
                "识别为 " + intent.getIntentLabel() + "，路由到 " + intent.getTargetAgent(),
                System.currentTimeMillis() - toolStart,
                Map.of("intent", intent)
        ));
        emitProgress(progressListener, AiPipelineStage.INTENT_RECOGNIZED, "已识别意图：" + intent.getIntentLabel(), Map.of("intent", intent));

        toolStart = System.currentTimeMillis();
        AgentPlan agentPlan = agentOrchestrator.plan(intent);
        toolCalls.add(ToolCallTrace.success(
                "plan_agent_route",
                "Agent 编排工具",
                "主 Agent：" + agentPlan.getPrimaryAgentName() + "，协作 Agent 数：" + agentPlan.getCollaborationAgents().size(),
                System.currentTimeMillis() - toolStart,
                Map.of("agentPlan", agentPlan)
        ));
        emitProgress(progressListener, AiPipelineStage.AGENT_PLANNED, "已生成 Agent 编排计划：" + agentPlan.getPrimaryAgentName(), Map.of("agentPlan", agentPlan));

        Optional<AiQueryResult> routedResult = agentRuntime.tryExecute(
                trimmedQuestion, intent, agentPlan, toolCalls, startTime, progressListener);
        if (routedResult.isPresent()) {
            metricsService.recordToolCalls(routedResult.get().getToolCalls());
            saveHistory(routedResult.get());
            return routedResult.get();
        }

        // === 第 1 层：精确匹配缓存 ===
        emitProgress(progressListener, AiPipelineStage.CACHE_LOOKUP, "正在检查精确匹配缓存", null);
        Optional<AiQueryResult> exactHit = cacheService.findByExactMatch(questionHash);
        if (exactHit.isPresent()) {
            AiQueryResult result = exactHit.get();
            result.setCacheLevel(AiCacheLevel.EXACT.code());
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            result.applyIntent(intent);
            result.applyAgentPlan(agentPlan);
            result.applyToolCalls(toolCalls);
            metricsService.recordToolCalls(toolCalls);
            metricsService.recordPipelineEvent("EXACT_CACHE 命中，跳过 LLM 生成：" + trimmedQuestion, agentPlan.getPrimaryAgent(), true);
            metricsService.recordCacheHit(AiCacheLevel.EXACT.code());
            saveHistory(trimmedQuestion, result.getGeneratedSql(), result.getRows(), result.getChartType(), AiCacheLevel.EXACT.code());
            emitProgress(progressListener, AiPipelineStage.CACHE_HIT, "精确缓存命中，跳过 SQL 生成", Map.of("cacheLevel", AiCacheLevel.EXACT.code()));
            return result;
        }

        // === 第 2 层：语义相似度缓存 ===
        emitProgress(progressListener, AiPipelineStage.SEMANTIC_LOOKUP, "正在检查语义相似缓存", null);
        Optional<AiQueryResult> semanticHit = cacheService.findBySemanticSimilarity(trimmedQuestion);
        if (semanticHit.isPresent()) {
            AiQueryResult result = semanticHit.get();
            result.setCacheLevel(AiCacheLevel.SEMANTIC.code());
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            result.applyIntent(intent);
            result.applyAgentPlan(agentPlan);
            result.applyToolCalls(toolCalls);
            metricsService.recordToolCalls(toolCalls);
            metricsService.recordPipelineEvent("SEMANTIC_CACHE 命中，复用相似查询：" + trimmedQuestion, agentPlan.getPrimaryAgent(), true);
            metricsService.recordCacheHit(AiCacheLevel.SEMANTIC.code());
            saveHistory(trimmedQuestion, result.getGeneratedSql(), result.getRows(), result.getChartType(), AiCacheLevel.SEMANTIC.code());
            emitProgress(progressListener, AiPipelineStage.CACHE_HIT, "语义缓存命中，已复用相似查询结果", Map.of("cacheLevel", AiCacheLevel.SEMANTIC.code()));
            return result;
        }

        // === 第 3 层：LLM 实时生成 ===
        metricsService.recordCacheMiss();
        emitProgress(progressListener, AiPipelineStage.CACHE_MISS, "缓存未命中，开始实时生成 SQL", null);
        String schemaContext = schemaContextProvider.getSchemaContext();
        emitProgress(progressListener, AiPipelineStage.GENERATE_SQL, "正在结合表结构生成 SQL", null);
        toolStart = System.currentTimeMillis();
        String sql = deepSeekProvider.generateSql(trimmedQuestion, schemaContext);
        toolCalls.add(ToolCallTrace.success(
                "generate_sql",
                "SQL 生成工具",
                "已生成候选 SQL",
                System.currentTimeMillis() - toolStart,
                Map.of("sql", sql)
        ));
        emitProgress(progressListener, AiPipelineStage.SQL_GENERATED, "SQL 已生成，正在进行安全校验", Map.of("sql", sql));

        // SQL 安全校验与 LIMIT 规范化
        toolStart = System.currentTimeMillis();
        SqlSafetyValidator.ValidationResult validation = sqlSafetyValidator.validateAndNormalize(sql);
        if (!validation.valid()) {
            String errorMessage = "生成的 SQL 不安全，已被拦截：" + validation.reason();
            toolCalls.add(ToolCallTrace.failure(
                    "validate_sql",
                    "SQL 安全校验工具",
                    "SQL 被安全策略拦截：" + validation.reason(),
                    System.currentTimeMillis() - toolStart,
                    Map.of("sql", sql, "reason", validation.reason())
            ));
            metricsService.recordSqlSafetyBlocked(validation.reason());
            metricsService.recordToolCalls(toolCalls);
            saveFailureHistory(trimmedQuestion, sql, intent, agentPlan, toolCalls, startTime, errorMessage);
            metricsService.recordAiFailure(errorMessage);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, errorMessage);
        }
        sql = validation.normalizedSql();
        toolCalls.add(ToolCallTrace.success(
                "validate_sql",
                "SQL 安全校验工具",
                "SQL 只读校验通过，已完成 LIMIT 规范化",
                System.currentTimeMillis() - toolStart,
                Map.of("readonly", true, "sql", sql)
        ));

        // 执行 SQL（使用只读数据源）
        List<Map<String, Object>> rows;
        List<String> columns;
        try {
            emitProgress(progressListener, AiPipelineStage.EXECUTE_SQL, "正在只读数据源中执行查询", Map.of("sql", sql));
            toolStart = System.currentTimeMillis();
            rows = readOnlyJdbcTemplate.queryForList(sql);
            if (rows.size() > maxResults) {
                rows = rows.subList(0, maxResults);
            }
            columns = rows.isEmpty() ? List.of() : new ArrayList<>(rows.get(0).keySet());
            toolCalls.add(ToolCallTrace.success(
                    "query_database",
                    "只读数据库查询工具",
                    "查询完成，返回 " + rows.size() + " 条结果",
                    System.currentTimeMillis() - toolStart,
                    Map.of("rowCount", rows.size(), "columns", columns)
            ));
            emitProgress(progressListener, AiPipelineStage.SQL_EXECUTED, "查询执行完成，正在整理结果", Map.of("rowCount", rows.size()));
        } catch (Exception e) {
            String errorMessage = "查询执行失败: " + e.getMessage();
            toolCalls.add(ToolCallTrace.failure(
                    "query_database",
                    "只读数据库查询工具",
                    "查询执行失败：" + e.getMessage(),
                    System.currentTimeMillis() - toolStart,
                    Map.of("sql", sql)
            ));
            log.error("SQL 执行失败: {}", sql, e);
            saveFailureHistory(trimmedQuestion, sql, intent, agentPlan, toolCalls, startTime, errorMessage);
            metricsService.recordAiFailure(errorMessage);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, errorMessage);
        }

        // 推断图表类型
        String chartType = chartTypeDetector.detect(sql);

        // 构建结果
        AiQueryResult result = AiQueryResult.of(
                trimmedQuestion, sql, rows, columns, chartType, AiCacheLevel.LLM.code(),
                System.currentTimeMillis() - startTime);
        result.applyIntent(intent);
        result.applyAgentPlan(agentPlan);

        emitProgress(progressListener, AiPipelineStage.GENERATE_INSIGHT, "正在生成数据洞察和推荐追问", Map.of("chartType", chartType));
        toolStart = System.currentTimeMillis();
        applyDataInsight(result);
        toolCalls.add(ToolCallTrace.success(
                "analyze_result",
                "结果洞察分析工具",
                "已生成摘要、洞察和推荐追问",
                System.currentTimeMillis() - toolStart,
                Map.of("insightCount", result.getInsights() == null ? 0 : result.getInsights().size())
        ));
        result.applyToolCalls(toolCalls);
        metricsService.recordToolCalls(toolCalls);
        metricsService.recordPipelineEvent("NL2SQL 查询完成：" + trimmedQuestion, agentPlan.getPrimaryAgent(), true);
        emitProgress(progressListener, AiPipelineStage.INSIGHT_GENERATED, "数据洞察已生成，正在写入缓存和历史", null);

        // 缓存结果（精确匹配 + 语义相似度两层）
        cacheService.save(questionHash, result, AiCacheLevel.EXACT.code());
        String normalizedHash = AiQueryCacheService.sha256(
                trimmedQuestion.toLowerCase().replaceAll("\\s+", " ").trim());
        cacheService.save(normalizedHash, result, AiCacheLevel.SEMANTIC.code());

        // 保存 pgvector 向量（异步写入，失败不影响主流程）
        cacheService.saveEmbedding(questionHash, trimmedQuestion, result);

        // 保存查询历史
        saveHistory(result);

        return result;
    }

    private void emitProgress(ProgressListener listener, String stage, String message, Integer progress, Object payload) {
        if (listener != null) {
            listener.onProgress(stage, message, progress, payload);
        }
    }

    private void emitProgress(ProgressListener listener, AiPipelineStage stage, String message, Object payload) {
        emitProgress(listener, stage.code(), message, stage.progress(), payload);
    }

    /**
     * 为查询结果生成前端可展示的摘要、关键洞察和推荐追问。
     */
    @SuppressWarnings("unchecked")
    private void applyDataInsight(AiQueryResult result) {
        try {
            List<Map<String, Object>> sampleRows = result.getRows() == null
                    ? Collections.emptyList()
                    : result.getRows().subList(0, Math.min(result.getRows().size(), INSIGHT_SAMPLE_ROW_LIMIT));
            Map<String, Object> insight = deepSeekProvider.generateDataInsights(
                    result.getQuestion(),
                    result.getGeneratedSql(),
                    result.getColumns(),
                    sampleRows,
                    result.getChartType()
            );
            result.applyInsight(
                    String.valueOf(insight.get("summary")),
                    (List<String>) insight.getOrDefault("insights", Collections.emptyList()),
                    (List<String>) insight.getOrDefault("suggestions", Collections.emptyList()),
                    insight.get("confidence") instanceof Number number ? number.doubleValue() : DEFAULT_INSIGHT_CONFIDENCE
            );
        } catch (Exception e) {
            log.warn("生成 AI 数据洞察失败，使用降级摘要: {}", e.getMessage());
            result.applyInsight(
                    buildFallbackSummary(result),
                    buildFallbackInsights(result),
                    buildFallbackSuggestions(result),
                    FALLBACK_INSIGHT_CONFIDENCE
            );
        }
    }

    private String buildFallbackSummary(AiQueryResult result) {
        int rowCount = result.getRows() == null ? 0 : result.getRows().size();
        if (rowCount == 0) {
            return "本次查询未返回匹配数据，可尝试放宽条件或更换提问方式。";
        }
        return "本次查询返回 " + rowCount + " 条结果，已自动整理为表格与推荐图表。";
    }

    private List<String> buildFallbackInsights(AiQueryResult result) {
        int rowCount = result.getRows() == null ? 0 : result.getRows().size();
        if (rowCount == 0) {
            return List.of("查询结果为空，当前条件下没有命中数据。", "可以尝试扩大时间范围、减少筛选条件或更换表达方式后重新查询。");
        }
        List<String> insights = new ArrayList<>();
        insights.add("结果共包含 " + rowCount + " 条记录，可结合表格查看明细。清单字段包括：" + String.join("、", result.getColumns()));
        insights.add("系统推荐使用 " + result.getChartType() + " 方式展示，便于观察主要分布或趋势。" );
        return insights;
    }

    private List<String> buildFallbackSuggestions(AiQueryResult result) {
        return List.of(
                "按时间维度查看趋势变化",
                "按分类或状态继续拆分结果",
                "对比上一周期的数据表现"
        );
    }

    private void saveHistory(AiQueryResult result) {
        if (result == null) {
            return;
        }
        saveHistory(result, AiHistoryStatus.SUCCESS.code(), null);
    }

    private void saveHistory(String question, String sql, List<Map<String, Object>> rows, String chartType, String cacheLevel) {
        AiQueryResult result = AiQueryResult.of(
                question,
                sql,
                rows,
                rows == null || rows.isEmpty() ? Collections.emptyList() : new ArrayList<>(rows.get(0).keySet()),
                chartType,
                cacheLevel,
                0
        );
        saveHistory(result, AiHistoryStatus.SUCCESS.code(), null);
    }

    private void saveFailureHistory(String question, String sql, IntentResult intent, AgentPlan agentPlan,
                                    List<ToolCallTrace> toolCalls, long startTime, String errorMessage) {
        AiQueryResult failure = AiQueryResult.of(
                question,
                sql,
                Collections.emptyList(),
                Collections.emptyList(),
                null,
                AiCacheLevel.LLM.code(),
                System.currentTimeMillis() - startTime
        );
        failure.applyIntent(intent);
        failure.applyAgentPlan(agentPlan);
        failure.applyToolCalls(toolCalls);
        saveHistory(failure, AiHistoryStatus.FAILURE.code(), errorMessage);
    }

    private void saveHistory(AiQueryResult result, String status, String errorMessage) {
        try {
            // 裁剪结果：只保存前 HISTORY_RESULT_ROW_LIMIT 行
            List<Map<String, Object>> safeRows = result.getRows() == null ? Collections.emptyList() : result.getRows();
            List<Map<String, Object>> trimmedRows = safeRows.size() > HISTORY_RESULT_ROW_LIMIT
                    ? safeRows.subList(0, HISTORY_RESULT_ROW_LIMIT) : safeRows;

            AiQueryHistory history = new AiQueryHistory();
            history.setUserId(SecurityUtils.getUserId());
            history.setQueryText(result.getQuestion());
            history.setGeneratedSql(result.getGeneratedSql());
            history.setQueryResult(objectMapper.writeValueAsString(trimmedRows));
            history.setChartType(result.getChartType());
            history.setCacheLevel(result.getCacheLevel());
            history.setIntentType(result.getIntent() == null ? null : result.getIntent().getIntentType());
            history.setAgentPlanJson(result.getAgentPlan() == null ? null : objectMapper.writeValueAsString(result.getAgentPlan()));
            history.setToolCallsJson(result.getToolCalls() == null ? null : objectMapper.writeValueAsString(result.getToolCalls()));
            history.setSummary(result.getSummary());
            history.setInsightsJson(result.getInsights() == null ? null : objectMapper.writeValueAsString(result.getInsights()));
            history.setSuggestionsJson(result.getSuggestions() == null ? null : objectMapper.writeValueAsString(result.getSuggestions()));
            history.setConfidence(result.getConfidence());
            history.setRowCount(safeRows.size());
            history.setDurationMs(result.getExecutionTimeMs());
            history.setStatus(status);
            history.setErrorMessage(errorMessage);
            history.setCreateTime(java.time.LocalDateTime.now());
            historyMapper.insert(history);
        } catch (Exception e) {
            log.warn("保存 AI 查询历史失败: {}", e.getMessage());
        }
    }
}
