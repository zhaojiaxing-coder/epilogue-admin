package com.epilogue.admin.modules.ai.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.common.log.OperationStatus;
import com.epilogue.admin.modules.ai.constant.AiCacheLevel;
import com.epilogue.admin.modules.ai.constant.AiChartType;
import com.epilogue.admin.modules.ai.constant.AiPipelineStage;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.service.AiQueryService;
import com.epilogue.admin.modules.system.mapper.OperationLogMapper;
import com.epilogue.admin.modules.system.model.OperationLog;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * 真实 Agent 运行时。
 *
 * <p>负责将意图识别与 Agent 计划落到可执行工具链。DATA_QUERY / CHART_GENERATION
 * 继续复用 NL2SQL 主链路，LOG_ANALYSIS / GENERAL_HELP 在这里直接执行。</p>
 *
 * @author epilogue
 */
@Component
public class AgentRuntime {

    /** 日志 Agent 首次检索阶段进度；低于 AGENT_EXECUTE 默认值，给后续分析阶段预留进度空间。 */
    private static final int LOG_AGENT_FETCH_PROGRESS = 42;
    /** Agent 结果的高置信度：用于规则分析结果确定性较高的场景。 */
    private static final double HIGH_CONFIDENCE = 0.88;
    /** Agent 结果的常规置信度：用于系统能力说明类确定性较高但不涉及真实数据查询的场景。 */
    private static final double NORMAL_CONFIDENCE = 0.86;
    /** Agent 结果的引导置信度：用于文件分析入口指引等非最终分析结果场景。 */
    private static final double GUIDANCE_CONFIDENCE = 0.84;
    /** 操作日志表格字段：记录创建时间。 */
    private static final String LOG_COLUMN_TIME = "time";
    /** 操作日志表格字段：操作标题。 */
    private static final String LOG_COLUMN_TITLE = "title";
    /** 操作日志表格字段：请求 URI。 */
    private static final String LOG_COLUMN_URI = "uri";
    /** 操作日志表格字段：操作人。 */
    private static final String LOG_COLUMN_OPERATOR = "operator";
    /** 操作日志表格字段：执行状态。 */
    private static final String LOG_COLUMN_STATUS = "status";
    /** 操作日志表格字段：接口耗时。 */
    private static final String LOG_COLUMN_COST_TIME = "costTime";
    /** 操作日志表格字段：错误信息。 */
    private static final String LOG_COLUMN_ERROR_MSG = "errorMsg";
    /** 能力说明表格字段：能力名称。 */
    private static final String ABILITY_COLUMN_NAME = "ability";
    /** 能力说明表格字段：能力描述。 */
    private static final String ABILITY_COLUMN_DESCRIPTION = "description";
    /** 能力说明表格字段：入口路径。 */
    private static final String ABILITY_COLUMN_ENTRY = "entry";
    /** 工具调用 payload 字段：Agent 名称。 */
    private static final String PAYLOAD_AGENT = "agent";
    /** 工具调用 payload 字段：样本数量。 */
    private static final String PAYLOAD_SAMPLE_SIZE = "sampleSize";
    private static final int LOG_SAMPLE_SIZE = 30;
    /** 慢请求判定阈值：超过 1000ms 的接口会被纳入慢请求统计。 */
    private static final long SLOW_REQUEST_THRESHOLD_MS = 1000L;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OperationLogMapper operationLogMapper;
    private final AiMetricsService metricsService;

    public AgentRuntime(OperationLogMapper operationLogMapper, AiMetricsService metricsService) {
        this.operationLogMapper = operationLogMapper;
        this.metricsService = metricsService;
    }

    /**
     * 尝试执行非 NL2SQL Agent。返回空表示继续走原 NL2SQL 主链路。
     */
    public Optional<AiQueryResult> tryExecute(String question,
                                             IntentResult intent,
                                             AgentPlan agentPlan,
                                             List<ToolCallTrace> toolCalls,
                                             long startTime,
                                             AiQueryService.ProgressListener progressListener) {
        IntentType type = IntentType.valueOf(intent.getIntentType());
        return switch (type) {
            case LOG_ANALYSIS -> Optional.of(executeLogAnalysis(question, intent, agentPlan, toolCalls, startTime, progressListener));
            case GENERAL_HELP -> Optional.of(executeGeneralHelp(question, intent, agentPlan, toolCalls, startTime, progressListener));
            case FILE_ANALYSIS -> Optional.of(executeFileAnalysisGuidance(question, intent, agentPlan, toolCalls, startTime, progressListener));
            case DATA_QUERY, CHART_GENERATION -> Optional.empty();
        };
    }

    private AiQueryResult executeLogAnalysis(String question,
                                             IntentResult intent,
                                             AgentPlan agentPlan,
                                             List<ToolCallTrace> toolCalls,
                                             long startTime,
                                             AiQueryService.ProgressListener progressListener) {
        emit(progressListener, AiPipelineStage.AGENT_EXECUTE, "日志分析智能体正在检索操作日志", LOG_AGENT_FETCH_PROGRESS, Map.of(PAYLOAD_AGENT, agentPlan.getPrimaryAgent()));

        long toolStart = System.currentTimeMillis();
        String keyword = extractLogKeyword(question);
        List<OperationLog> logs = queryLogs(keyword, LOG_SAMPLE_SIZE);
        toolCalls.add(ToolCallTrace.success(
                "query_operation_log",
                "操作日志检索工具",
                "检索最近操作日志 " + logs.size() + " 条" + (keyword.isBlank() ? "" : "，关键词：" + keyword),
                System.currentTimeMillis() - toolStart,
                Map.of("keyword", keyword, PAYLOAD_SAMPLE_SIZE, logs.size())
        ));

        emit(progressListener, AiPipelineStage.AGENT_ANALYZE, "正在统计失败、慢请求和错误信息", Map.of(PAYLOAD_SAMPLE_SIZE, logs.size()));
        toolStart = System.currentTimeMillis();
        LogAnalysis analysis = analyzeLogs(logs);
        List<Map<String, Object>> rows = buildLogRows(logs);
        List<String> insights = buildLogInsights(analysis);
        List<String> suggestions = List.of(
                "查看最近失败接口",
                "统计慢请求 Top 10",
                "分析某个操作人的异常日志"
        );
        toolCalls.add(ToolCallTrace.success(
                "analyze_operation_log",
                "日志规则分析工具",
                "完成失败率、慢请求和错误 Top 分析",
                System.currentTimeMillis() - toolStart,
                Map.of("failedCount", analysis.failedCount(), "slowCount", analysis.slowCount())
        ));

        AiQueryResult result = AiQueryResult.of(
                question,
                "-- LOG_ANALYSIS_AGENT: SELECT latest operation logs and aggregate failures / slow requests",
                rows,
                List.of(LOG_COLUMN_TIME, LOG_COLUMN_TITLE, LOG_COLUMN_URI, LOG_COLUMN_OPERATOR, LOG_COLUMN_STATUS, LOG_COLUMN_COST_TIME, LOG_COLUMN_ERROR_MSG),
                AiChartType.TABLE.code(),
                AiCacheLevel.AGENT.code(),
                System.currentTimeMillis() - startTime
        );
        result.applyIntent(intent);
        result.applyAgentPlan(agentPlan);
        result.applyToolCalls(toolCalls);
        result.applyInsight(buildLogSummary(analysis), insights, suggestions, HIGH_CONFIDENCE);
        metricsService.recordPipelineEvent("LOG_ANALYSIS 执行完成：" + question, agentPlan.getPrimaryAgent(), true);
        emit(progressListener, AiPipelineStage.DONE, "日志分析智能体执行完成", Map.of("rowCount", rows.size()));
        return result;
    }

    private AiQueryResult executeGeneralHelp(String question,
                                             IntentResult intent,
                                             AgentPlan agentPlan,
                                             List<ToolCallTrace> toolCalls,
                                             long startTime,
                                             AiQueryService.ProgressListener progressListener) {
        emit(progressListener, AiPipelineStage.AGENT_EXECUTE, "通用问答智能体正在整理系统 AI 能力", Map.of(PAYLOAD_AGENT, agentPlan.getPrimaryAgent()));
        long toolStart = System.currentTimeMillis();
        List<Map<String, Object>> rows = List.of(
                ability("自然语言数据查询", "输入统计/排行/分布类问题，自动生成只读 SQL 并返回表格与图表", "/ai/query"),
                ability("日志分析", "输入失败、异常、接口耗时等问题，自动检索操作日志并生成规则化洞察", "/ai/query"),
                ability("图表生成", "输入趋势、柱状图、饼图等诉求，自动推荐图表类型", "/ai/query"),
                ability("文件分析", "上传图片或 PDF，自动识别内容、OCR 文本并生成摘要", "/ai/file/analyze")
        );
        toolCalls.add(ToolCallTrace.success(
                "answer_general_question",
                "通用能力说明工具",
                "已生成系统 AI 能力说明",
                System.currentTimeMillis() - toolStart,
                Map.of("abilityCount", rows.size())
        ));

        AiQueryResult result = AiQueryResult.of(
                question,
                "-- GENERAL_AGENT: capability guide without SQL execution",
                rows,
                List.of(ABILITY_COLUMN_NAME, ABILITY_COLUMN_DESCRIPTION, ABILITY_COLUMN_ENTRY),
                AiChartType.TABLE.code(),
                AiCacheLevel.AGENT.code(),
                System.currentTimeMillis() - startTime
        );
        result.applyIntent(intent);
        result.applyAgentPlan(agentPlan);
        result.applyToolCalls(toolCalls);
        result.applyInsight(
                "我可以帮助你完成自然语言查数、日志异常分析、图表生成和文件内容分析。",
                List.of(
                        "数据查询适合问：本月用户数、各状态订单分布、Top 排行等。",
                        "日志分析适合问：最近失败接口、异常原因、慢请求统计等。",
                        "文件分析需要走上传入口，支持图片和 PDF。"
                ),
                List.of("统计最近 7 天用户增长", "分析最近失败接口", "生成本月数据趋势图"),
                NORMAL_CONFIDENCE
        );
        metricsService.recordPipelineEvent("GENERAL_HELP 执行完成：" + question, agentPlan.getPrimaryAgent(), true);
        emit(progressListener, AiPipelineStage.DONE, "通用问答智能体执行完成", Map.of("rowCount", rows.size()));
        return result;
    }

    private AiQueryResult executeFileAnalysisGuidance(String question,
                                                      IntentResult intent,
                                                      AgentPlan agentPlan,
                                                      List<ToolCallTrace> toolCalls,
                                                      long startTime,
                                                      AiQueryService.ProgressListener progressListener) {
        emit(progressListener, AiPipelineStage.AGENT_EXECUTE, "文件分析智能体需要文件上传输入", Map.of(PAYLOAD_AGENT, agentPlan.getPrimaryAgent()));
        long toolStart = System.currentTimeMillis();
        List<Map<String, Object>> rows = List.of(
                ability("文件分析入口", "请在 AI 文件分析页面上传图片或 PDF 后执行分析", "/ai/file"),
                ability("支持格式", "PNG、JPG、GIF、WebP、PDF，单文件最大 10MB", "/ai/file"),
                ability("输出内容", "OCR 文本、内容描述、摘要和文件分析 Pipeline", "/ai/file")
        );
        toolCalls.add(ToolCallTrace.success(
                "guide_file_analysis",
                "文件分析引导工具",
                "文本查询接口无法携带文件，已返回上传入口指引",
                System.currentTimeMillis() - toolStart,
                Map.of("entry", "/ai/file")
        ));

        AiQueryResult result = AiQueryResult.of(
                question,
                "-- FILE_ANALYSIS_AGENT: requires multipart file upload, route to /ai/file/analyze",
                rows,
                List.of(ABILITY_COLUMN_NAME, ABILITY_COLUMN_DESCRIPTION, ABILITY_COLUMN_ENTRY),
                AiChartType.TABLE.code(),
                AiCacheLevel.AGENT.code(),
                System.currentTimeMillis() - startTime
        );
        result.applyIntent(intent);
        result.applyAgentPlan(agentPlan);
        result.applyToolCalls(toolCalls);
        result.applyInsight(
                "文件分析需要上传真实文件，请使用 AI 文件分析页面完成多模态解析。",
                List.of("文本查询接口只接收 question，不能承载 multipart 文件内容。", "文件上传接口会执行魔数校验、图片压缩和 Qwen-VL 分析。"),
                List.of("去 AI 文件分析页面上传 PDF", "上传截图并生成摘要"),
                GUIDANCE_CONFIDENCE
        );
        metricsService.recordPipelineEvent("FILE_ANALYSIS 引导完成：" + question, agentPlan.getPrimaryAgent(), true);
        emit(progressListener, AiPipelineStage.DONE, "文件分析引导完成", Map.of("rowCount", rows.size()));
        return result;
    }

    private List<OperationLog> queryLogs(String keyword, int limit) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        applyKeyword(wrapper, keyword);
        wrapper.orderByDesc(OperationLog::getCreateTime).last("LIMIT " + limit);
        return operationLogMapper.selectList(wrapper);
    }

    private void applyKeyword(LambdaQueryWrapper<OperationLog> wrapper, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return;
        }
        wrapper.and(w -> w.like(OperationLog::getTitle, keyword)
                .or().like(OperationLog::getRequestUri, keyword)
                .or().like(OperationLog::getOperatorName, keyword)
                .or().like(OperationLog::getErrorMsg, keyword));
    }

    private LogAnalysis analyzeLogs(List<OperationLog> logs) {
        long failedCount = logs.stream().filter(log -> OperationStatus.FAILURE.equals(log.getStatus())).count();
        long slowCount = logs.stream().filter(log -> log.getCostTime() != null && log.getCostTime() >= SLOW_REQUEST_THRESHOLD_MS).count();
        long maxCost = logs.stream()
                .map(OperationLog::getCostTime)
                .filter(cost -> cost != null)
                .max(Comparator.naturalOrder())
                .orElse(0L);
        Map<String, Long> errorTop = logs.stream()
                .filter(log -> log.getErrorMsg() != null && !log.getErrorMsg().isBlank())
                .collect(Collectors.groupingBy(OperationLog::getErrorMsg, LinkedHashMap::new, Collectors.counting()));
        return new LogAnalysis(logs.size(), failedCount, slowCount, maxCost, errorTop);
    }

    private List<Map<String, Object>> buildLogRows(List<OperationLog> logs) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (OperationLog log : logs) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(LOG_COLUMN_TIME, log.getCreateTime() == null ? "" : DATE_TIME_FORMATTER.format(log.getCreateTime()));
            row.put(LOG_COLUMN_TITLE, log.getTitle());
            row.put(LOG_COLUMN_URI, log.getRequestUri());
            row.put(LOG_COLUMN_OPERATOR, log.getOperatorName());
            row.put(LOG_COLUMN_STATUS, OperationStatus.SUCCESS.equals(log.getStatus()) ? "成功" : "失败");
            row.put(LOG_COLUMN_COST_TIME, log.getCostTime() == null ? 0 : log.getCostTime());
            row.put(LOG_COLUMN_ERROR_MSG, log.getErrorMsg());
            rows.add(row);
        }
        return rows;
    }

    private String buildLogSummary(LogAnalysis analysis) {
        if (analysis.total() == 0) {
            return "未检索到匹配的操作日志，建议扩大关键词或查看最近全量日志。";
        }
        return "共分析最近 " + analysis.total() + " 条操作日志，失败 " + analysis.failedCount()
                + " 条，慢请求 " + analysis.slowCount() + " 条，最大耗时 " + analysis.maxCost() + "ms。";
    }

    private List<String> buildLogInsights(LogAnalysis analysis) {
        List<String> insights = new ArrayList<>();
        if (analysis.total() == 0) {
            insights.add("当前关键词没有匹配日志，可以尝试输入接口路径、操作人或异常关键词。");
            return insights;
        }
        double failedRate = analysis.failedCount() * 100.0 / analysis.total();
        insights.add(String.format(Locale.ROOT, "失败率 %.1f%%，%s。", failedRate, failedRate > 20 ? "建议优先排查错误接口" : "整体失败率处于可控范围"));
        insights.add("慢请求阈值按 " + SLOW_REQUEST_THRESHOLD_MS + "ms 计算，共发现 " + analysis.slowCount() + " 条慢请求。");
        if (!analysis.errorTop().isEmpty()) {
            String topError = analysis.errorTop().entrySet().iterator().next().getKey();
            insights.add("最高频错误信息：" + topError);
        } else {
            insights.add("样本内未发现明确错误信息，失败原因可进一步结合接口返回和 traceId 排查。");
        }
        return insights;
    }

    private Map<String, Object> ability(String ability, String description, String entry) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put(ABILITY_COLUMN_NAME, ability);
        row.put(ABILITY_COLUMN_DESCRIPTION, description);
        row.put(ABILITY_COLUMN_ENTRY, entry);
        return row;
    }

    private String extractLogKeyword(String question) {
        if (question == null || question.isBlank()) {
            return "";
        }
        String keyword = question
                .replaceAll("(?i)log|trace|error|exception", " ")
                .replaceAll("日志|操作记录|失败|异常|报错|错误|接口|耗时|最近|分析|查看|查询|统计|一下", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (keyword.length() > 50) {
            return keyword.substring(0, 50);
        }
        return keyword;
    }

    private void emit(AiQueryService.ProgressListener listener, String stage, String message, Integer progress, Object payload) {
        if (listener != null) {
            listener.onProgress(stage, message, progress, payload);
        }
    }

    private void emit(AiQueryService.ProgressListener listener, AiPipelineStage stage, String message, Object payload) {
        emit(listener, stage.code(), message, stage.progress(), payload);
    }

    private void emit(AiQueryService.ProgressListener listener, AiPipelineStage stage, String message, Integer progress, Object payload) {
        emit(listener, stage.code(), message, progress, payload);
    }

    private record LogAnalysis(int total, long failedCount, long slowCount, long maxCost, Map<String, Long> errorTop) {
    }
}
