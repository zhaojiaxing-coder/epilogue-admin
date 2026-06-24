package com.epilogue.admin.modules.ai.model;

import lombok.Getter;
import lombok.Setter;

import com.epilogue.admin.modules.ai.query.IntentResult;
import com.epilogue.admin.modules.ai.query.AgentPlan;
import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI 查询结果模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class AiQueryResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String question;
    private String generatedSql;
    private List<Map<String, Object>> rows;
    private List<String> columns;
    private String chartType;
    private String cacheLevel;
    private long executionTimeMs;
    private String summary;
    private List<String> insights;
    private List<String> suggestions;
    private Double confidence;
    private IntentResult intent;
    private AgentPlan agentPlan;
    private List<ToolCallTrace> toolCalls = new ArrayList<>();
    private boolean requiresClarification;
    private String clarificationQuestion;
    private List<String> clarificationOptions = new ArrayList<>();

    public AiQueryResult() {}

    public static AiQueryResult of(String question, String generatedSql,
                                    List<Map<String, Object>> rows, List<String> columns,
                                    String chartType, String cacheLevel, long executionTimeMs) {
        AiQueryResult result = new AiQueryResult();
        result.question = question;
        result.generatedSql = generatedSql;
        result.rows = rows;
        result.columns = columns;
        result.chartType = chartType;
        result.cacheLevel = cacheLevel;
        result.executionTimeMs = executionTimeMs;
        return result;
    }

    public void applyInsight(String summary, List<String> insights, List<String> suggestions, Double confidence) {
        this.summary = summary;
        this.insights = insights;
        this.suggestions = suggestions;
        this.confidence = confidence;
    }

    public void applyIntent(IntentResult intent) {
        this.intent = intent;
    }

    public void applyAgentPlan(AgentPlan agentPlan) {
        this.agentPlan = agentPlan;
    }

    public void applyToolCalls(List<ToolCallTrace> toolCalls) {
        this.toolCalls = toolCalls == null ? new ArrayList<>() : toolCalls;
    }

    public void applyClarification(String question, List<String> options) {
        this.requiresClarification = true;
        this.clarificationQuestion = question;
        this.clarificationOptions = options == null ? new ArrayList<>() : options;
    }

}
