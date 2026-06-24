package com.epilogue.admin.modules.ai.dto;

import com.epilogue.admin.modules.ai.query.AgentPlan;
import com.epilogue.admin.modules.ai.query.IntentResult;
import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * NL2SQL 查询响应。
 *
 * @author epilogue
 */
@Data
@Builder
public class Nl2SqlResponse implements Serializable {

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
    private List<ToolCallTrace> toolCalls;
    private boolean requiresClarification;
    private String clarificationQuestion;
    private List<String> clarificationOptions;
}
