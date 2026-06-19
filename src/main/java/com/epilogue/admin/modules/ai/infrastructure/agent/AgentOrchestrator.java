package com.epilogue.admin.modules.ai.infrastructure.agent;

import com.epilogue.admin.modules.ai.infrastructure.intent.IntentResult;
import com.epilogue.admin.modules.ai.infrastructure.intent.IntentType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 轻量级多 Agent 编排器。
 *
 * <p>根据意图识别结果生成执行计划，当前阶段以确定性路由为主，便于论文中阐述“意图识别驱动的 Agent 编排”。</p>
 *
 * @author epilogue
 */
@Component
public class AgentOrchestrator {

    public AgentPlan plan(IntentResult intent) {
        IntentType type = IntentType.valueOf(intent.getIntentType());
        return switch (type) {
            case LOG_ANALYSIS -> AgentPlan.of(
                    "LOG_ANALYSIS_AGENT",
                    "日志分析智能体",
                    List.of("INSIGHT_AGENT", "CHART_AGENT"),
                    List.of("recognize_intent", "query_operation_log", "analyze_result", "recommend_chart"),
                    "面向异常排查场景，优先检索操作日志并生成原因分析与趋势图"
            );
            case FILE_ANALYSIS -> AgentPlan.of(
                    "FILE_ANALYSIS_AGENT",
                    "文件分析智能体",
                    List.of("INSIGHT_AGENT"),
                    List.of("recognize_intent", "analyze_file", "extract_summary", "recommend_next_question"),
                    "面向文件理解场景，优先解析文件内容并输出摘要与结构化信息"
            );
            case CHART_GENERATION -> AgentPlan.of(
                    "CHART_AGENT",
                    "图表生成智能体",
                    List.of("NL2SQL_AGENT", "INSIGHT_AGENT"),
                    List.of("recognize_intent", "generate_sql", "query_database", "recommend_chart", "analyze_result"),
                    "面向可视化场景，优先生成可图表化的数据集并推荐图表类型"
            );
            case GENERAL_HELP -> AgentPlan.of(
                    "GENERAL_AGENT",
                    "通用问答智能体",
                    List.of(),
                    List.of("recognize_intent", "answer_general_question"),
                    "面向通用帮助场景，提供系统能力说明与建议提问方式"
            );
            case DATA_QUERY -> AgentPlan.of(
                    "NL2SQL_AGENT",
                    "自然语言查询智能体",
                    List.of("INSIGHT_AGENT", "CHART_AGENT"),
                    List.of("recognize_intent", "generate_sql", "validate_sql", "query_database", "analyze_result", "recommend_chart"),
                    "面向结构化数据分析场景，采用 NL2SQL 查询、只读执行、洞察总结的多级链路"
            );
        };
    }
}
