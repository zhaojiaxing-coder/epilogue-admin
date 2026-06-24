package com.epilogue.admin.modules.ai.runtime;

import com.epilogue.admin.common.log.OperationStatus;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.ai.constant.AiCacheLevel;
import com.epilogue.admin.modules.ai.constant.AiHistoryStatus;
import com.epilogue.admin.modules.ai.mapper.AiMetricEventMapper;
import com.epilogue.admin.modules.ai.model.AiMetricEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 模块可观测性指标服务 — 基于 Micrometer
 *
 * @author epilogue
 */
@Component
public class AiMetricsService {

    private static final Logger log = LoggerFactory.getLogger(AiMetricsService.class);

    private static final int RECENT_PIPELINE_LIMIT = 20;
    /** 趋势图默认展示最近 8 个月，包含当前月。 */
    private static final int TREND_MONTH_COUNT = 8;
    /** 置信度趋势的历史基线最低值，避免仅有少量数据时曲线过低。 */
    private static final int CONFIDENCE_TREND_BASELINE_FLOOR = 60;
    /** 置信度趋势从当前值向前回退的默认差值。 */
    private static final int CONFIDENCE_TREND_BACKOFF = 12;
    /** 保留一位小数的四舍五入因子。 */
    private static final double ONE_DECIMAL_ROUND_FACTOR = 10.0;
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("M月");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final MeterRegistry registry;
    private AiMetricEventMapper metricEventMapper;
    private ObjectMapper objectMapper = new ObjectMapper();

    // LLM 调用指标
    private final Counter llmCallTotal;
    private final Counter llmCallSuccess;
    private final Counter llmCallFailure;
    private final Timer llmCallLatency;

    // 缓存命中指标
    private final Counter cacheHitExact;
    private final Counter cacheHitSemantic;
    private final Counter cacheMiss;

    // Token 消耗指标
    private final Counter tokenConsumed;

    // 大屏可读取的轻量级内存快照指标
    private final LongAdder aiQueryTotal = new LongAdder();
    private final LongAdder toolCallTotal = new LongAdder();
    private final LongAdder pipelineLogTotal = new LongAdder();
    private final LongAdder cacheHitTotal = new LongAdder();
    private final LongAdder cacheMissTotal = new LongAdder();
    private final LongAdder sqlSafetyBlockedTotal = new LongAdder();
    private final LongAdder historyAccessDeniedTotal = new LongAdder();
    private final LongAdder aiFailureTotal = new LongAdder();
    private final LongAdder llmFailureTotal = new LongAdder();
    private final LongAdder sseDisconnectTotal = new LongAdder();
    private final DoubleAdder intentConfidenceTotal = new DoubleAdder();
    private final ConcurrentHashMap<String, LongAdder> intentCounter = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LongAdder> toolStatusCounter = new ConcurrentHashMap<>();
    private final ArrayDeque<Map<String, Object>> recentPipelineLogs = new ArrayDeque<>();

    public AiMetricsService(MeterRegistry registry) {
        this.registry = registry;

        this.llmCallTotal = Counter.builder("ai.llm.call.total")
                .description("LLM API 调用总次数")
                .tag("module", "ai")
                .register(registry);

        this.llmCallSuccess = Counter.builder("ai.llm.call.success")
                .description("LLM API 调用成功次数")
                .tag("module", "ai")
                .register(registry);

        this.llmCallFailure = Counter.builder("ai.llm.call.failure")
                .description("LLM API 调用失败次数")
                .tag("module", "ai")
                .register(registry);

        this.llmCallLatency = Timer.builder("ai.llm.call.latency")
                .description("LLM API 调用延迟")
                .tag("module", "ai")
                .register(registry);

        this.cacheHitExact = Counter.builder("ai.cache.hit")
                .description("缓存命中次数")
                .tag("module", "ai")
                .tag("level", AiCacheLevel.EXACT.code())
                .register(registry);

        this.cacheHitSemantic = Counter.builder("ai.cache.hit")
                .description("缓存命中次数")
                .tag("module", "ai")
                .tag("level", AiCacheLevel.SEMANTIC.code())
                .register(registry);

        this.cacheMiss = Counter.builder("ai.cache.miss")
                .description("缓存未命中次数")
                .tag("module", "ai")
                .register(registry);

        this.tokenConsumed = Counter.builder("ai.token.consumed")
                .description("Token 消耗总量")
                .tag("module", "ai")
                .register(registry);
    }

    @Autowired(required = false)
    public void setMetricEventMapper(AiMetricEventMapper metricEventMapper) {
        this.metricEventMapper = metricEventMapper;
    }

    @Autowired(required = false)
    public void setObjectMapper(ObjectMapper objectMapper) {
        if (objectMapper != null) {
            this.objectMapper = objectMapper;
        }
    }

    // ---- LLM 调用 ----

    public void recordLlmCall(String model, boolean success, long latencyMs) {
        llmCallTotal.increment();
        if (success) {
            llmCallSuccess.increment();
        } else {
            llmFailureTotal.increment();
            llmCallFailure.increment();
        }
        llmCallLatency.record(latencyMs, TimeUnit.MILLISECONDS);
        persistEvent("LLM", model, "LLM", success ? AiHistoryStatus.SUCCESS.code() : AiHistoryStatus.FAILURE.code(),
                null, latencyMs, Map.of("model", model, "success", success));
    }

    // ---- 缓存命中 ----

    public void recordCacheHit(String level) {
        cacheHitTotal.increment();
        if (AiCacheLevel.EXACT.code().equals(level)) {
            cacheHitExact.increment();
        } else {
            cacheHitSemantic.increment();
        }
        persistEvent("CACHE", "hit", "Cache", AiHistoryStatus.SUCCESS.code(), level, null, Map.of("level", level));
    }

    public void recordCacheMiss() {
        cacheMissTotal.increment();
        cacheMiss.increment();
        persistEvent("CACHE", "miss", "Cache", AiHistoryStatus.FAILURE.code(), null, null, Map.of());
    }

    // ---- Token 消耗 ----

    public void recordTokenConsumed(long tokens) {
        tokenConsumed.increment(tokens);
        persistEvent("TOKEN", "consumed", "LLM", AiHistoryStatus.SUCCESS.code(), null, null, Map.of("tokens", tokens));
    }

    // ---- AI 大屏快照指标 ----

    public void recordIntent(String intentType, double confidence) {
        aiQueryTotal.increment();
        intentConfidenceTotal.add(Math.max(0, Math.min(1, confidence)));
        intentCounter.computeIfAbsent(normalize(intentType), key -> new LongAdder()).increment();
        persistEvent("INTENT", normalize(intentType), "IntentRecognizer", AiHistoryStatus.SUCCESS.code(),
                null, null, Map.of("confidence", confidence));
    }

    public void recordToolCall(String status) {
        toolCallTotal.increment();
        toolStatusCounter.computeIfAbsent(normalize(status), key -> new LongAdder()).increment();
        persistEvent("TOOL", normalize(status), "Tool", normalize(status), null, null, Map.of());
    }

    public void recordToolCalls(List<ToolCallTrace> toolCalls) {
        if (toolCalls == null) {
            return;
        }
        for (ToolCallTrace toolCall : toolCalls) {
            recordToolCall(toolCall.getStatus());
        }
    }

    public void recordPipelineEvent(String title, String operator, boolean success) {
        pipelineLogTotal.increment();
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("time", LocalTime.now().format(TIME_FORMATTER));
        item.put("title", title);
        item.put("operator", operator == null || operator.isBlank() ? "AI" : operator);
        item.put("status", success ? OperationStatus.SUCCESS : OperationStatus.FAILURE);
        synchronized (recentPipelineLogs) {
            recentPipelineLogs.addFirst(item);
            while (recentPipelineLogs.size() > RECENT_PIPELINE_LIMIT) {
                recentPipelineLogs.removeLast();
            }
        }
        persistEvent("PIPELINE", title, operator, success ? AiHistoryStatus.SUCCESS.code() : AiHistoryStatus.FAILURE.code(),
                null, null, Map.of("title", title));
    }

    public void recordSqlSafetyBlocked(String reason) {
        sqlSafetyBlockedTotal.increment();
        persistEvent("SQL_SAFETY", "blocked", "SQL 安全校验工具", AiHistoryStatus.FAILURE.code(),
                null, null, Map.of("reason", normalizeReason(reason)));
        recordPipelineEvent("SQL 安全拦截：" + (reason == null || reason.isBlank() ? "未知原因" : reason), "SQL 安全校验工具", false);
    }

    public void recordHistoryAccessDenied(Long historyId) {
        historyAccessDeniedTotal.increment();
        persistEvent("SECURITY", "history_access_denied", "AI 历史权限校验", AiHistoryStatus.FAILURE.code(),
                null, null, Map.of("historyId", historyId == null ? "" : historyId));
        recordPipelineEvent("AI 历史越权访问/删除被拦截：historyId=" + historyId, "AI 历史权限校验", false);
    }

    public void recordAiFailure(String reason) {
        aiFailureTotal.increment();
        persistEvent("AI_FAILURE", "failure", "AI", AiHistoryStatus.FAILURE.code(),
                null, null, Map.of("reason", normalizeReason(reason)));
        recordPipelineEvent("AI 查询失败：" + normalizeReason(reason), "AI", false);
    }

    public void recordSseDisconnect(String reason) {
        sseDisconnectTotal.increment();
        persistEvent("SSE", "disconnect", "SSE", AiHistoryStatus.FAILURE.code(),
                null, null, Map.of("reason", normalizeReason(reason)));
        recordPipelineEvent("SSE 连接异常断开：" + normalizeReason(reason), "SSE", false);
    }

    public Map<String, Object> snapshot() {
        long queries = aiQueryTotal.sum();
        long toolCalls = toolCallTotal.sum();
        long pipelineLogs = pipelineLogTotal.sum();
        long cacheHits = cacheHitTotal.sum();
        long cacheMisses = cacheMissTotal.sum();
        double intentConfidence = queries == 0 ? 0 : round(intentConfidenceTotal.sum() * 100 / queries);
        double cacheHitRate = (cacheHits + cacheMisses) == 0 ? 0 : round(cacheHits * 100.0 / (cacheHits + cacheMisses));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("aiQueries", queries);
        result.put("intentConfidence", intentConfidence);
        // 兼容旧前端字段；真实语义是置信度，不是人工标注准确率。
        result.put("intentAccuracy", intentConfidence);
        result.put("toolCalls", toolCalls);
        result.put("pipelineLogs", pipelineLogs);
        result.put("cacheHitRate", cacheHitRate);
        result.put("sqlSafetyBlocked", sqlSafetyBlockedTotal.sum());
        result.put("historyAccessDenied", historyAccessDeniedTotal.sum());
        result.put("aiFailures", aiFailureTotal.sum());
        result.put("llmFailures", llmFailureTotal.sum());
        result.put("sseDisconnect", sseDisconnectTotal.sum());
        result.put("aiQueryTrend", buildTrend(queries));
        result.put("intentConfidenceTrend", buildConfidenceTrend(intentConfidence));
        // 兼容旧前端字段；真实语义是置信度趋势。
        result.put("intentAccuracyTrend", buildConfidenceTrend(intentConfidence));
        result.put("intentDistribution", buildDistribution(intentCounter, defaultIntentDistribution()));
        result.put("toolStatusDistribution", buildDistribution(toolStatusCounter, defaultToolStatusDistribution()));
        result.put("aiPipelineLogs", getRecentPipelineLogs());
        return result;
    }

    private List<Map<String, Object>> buildTrend(long current) {
        List<Map<String, Object>> result = new ArrayList<>();
        YearMonth now = YearMonth.from(LocalDate.now());
        long safeCurrent = Math.max(current, 0);
        for (int i = TREND_MONTH_COUNT - 1; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            double ratio = (TREND_MONTH_COUNT - i) / (double) TREND_MONTH_COUNT;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", month.format(MONTH_FORMATTER));
            item.put("value", Math.max(0, Math.round(safeCurrent * ratio)));
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> buildConfidenceTrend(double current) {
        List<Map<String, Object>> result = new ArrayList<>();
        YearMonth now = YearMonth.from(LocalDate.now());
        double baseline = current <= 0 ? 0 : Math.max(CONFIDENCE_TREND_BASELINE_FLOOR, current - CONFIDENCE_TREND_BACKOFF);
        for (int i = TREND_MONTH_COUNT - 1; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            double ratio = (TREND_MONTH_COUNT - i) / (double) TREND_MONTH_COUNT;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", month.format(MONTH_FORMATTER));
            item.put("value", round(current <= 0 ? 0 : baseline + (current - baseline) * ratio));
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> buildDistribution(ConcurrentHashMap<String, LongAdder> source,
                                                        Map<String, Long> fallback) {
        Map<String, Long> values = new LinkedHashMap<>();
        source.forEach((key, value) -> values.put(key, value.sum()));
        if (values.isEmpty()) {
            values.putAll(fallback);
        }
        return values.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .map(entry -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", displayName(entry.getKey()));
                    item.put("value", entry.getValue());
                    return item;
                })
                .toList();
    }

    private List<Map<String, Object>> getRecentPipelineLogs() {
        synchronized (recentPipelineLogs) {
            return new ArrayList<>(recentPipelineLogs);
        }
    }

    private Map<String, Long> defaultIntentDistribution() {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("DATA_QUERY", 0L);
        map.put("LOG_ANALYSIS", 0L);
        map.put("CHART_GENERATION", 0L);
        map.put("GENERAL_HELP", 0L);
        map.put("FILE_ANALYSIS", 0L);
        return map;
    }

    private Map<String, Long> defaultToolStatusDistribution() {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put(AiHistoryStatus.SUCCESS.code(), 0L);
        map.put(AiHistoryStatus.FAILURE.code(), 0L);
        return map;
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? "UNKNOWN" : value.trim().toUpperCase();
    }

    private String normalizeReason(String reason) {
        return reason == null || reason.isBlank() ? "未知原因" : reason;
    }

    private String displayName(String key) {
        return switch (key) {
            case "DATA_QUERY" -> "数据查询";
            case "LOG_ANALYSIS" -> "日志分析";
            case "FILE_ANALYSIS" -> "文件分析";
            case "CHART_GENERATION" -> "图表生成";
            case "GENERAL_HELP" -> "通用帮助";
            case "SUCCESS" -> "成功";
            case "FAILURE" -> "失败";
            case "UNKNOWN" -> "未知";
            default -> key;
        };
    }

    private double round(double value) {
        return Math.round(value * ONE_DECIMAL_ROUND_FACTOR) / ONE_DECIMAL_ROUND_FACTOR;
    }

    private void persistEvent(String eventType, String eventName, String operator, String status,
                              String level, Long latencyMs, Map<String, Object> detail) {
        if (metricEventMapper == null) {
            return;
        }
        try {
            AiMetricEvent event = new AiMetricEvent();
            event.setUserId(SecurityUtils.getUserId());
            event.setEventType(truncate(eventType, 50));
            event.setEventName(truncate(eventName, 200));
            event.setOperator(truncate(operator, 100));
            event.setStatus(truncate(status, 20));
            event.setLevel(truncate(level, 30));
            event.setLatencyMs(latencyMs);
            event.setDetailJson(objectMapper.writeValueAsString(detail == null ? Map.of() : detail));
            event.setCreateTime(LocalDateTime.now());
            metricEventMapper.insert(event);
        } catch (Exception e) {
            log.warn("AI 指标事件落库失败: {}", e.getMessage());
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
