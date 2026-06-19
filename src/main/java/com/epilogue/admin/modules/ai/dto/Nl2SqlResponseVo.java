package com.epilogue.admin.modules.ai.dto;

import com.epilogue.admin.modules.ai.infrastructure.agent.AgentPlan;
import com.epilogue.admin.modules.ai.infrastructure.intent.IntentResult;
import com.epilogue.admin.modules.ai.infrastructure.tool.ToolCallTrace;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * NL2SQL 查询响应 VO
 *
 * @author epilogue
 */
@Data
@Builder
public class Nl2SqlResponseVo {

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
}
