package com.epilogue.admin.modules.ai.query;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Agent 编排器测试。验证各意图类型路由到正确的主 Agent 与工具链。
 */
class AgentOrchestratorTest {

    private final AgentOrchestrator orchestrator = new AgentOrchestrator();

    private AgentPlan planFor(IntentType type) {
        return orchestrator.plan(IntentResult.of(type, 0.9, "test"));
    }

    @Test
    @DisplayName("数据查询路由到 NL2SQL 主 Agent，工具链含 SQL 生成与校验")
    void dataQueryPlan() {
        AgentPlan plan = planFor(IntentType.DATA_QUERY);
        assertEquals("NL2SQL_AGENT", plan.getPrimaryAgent());
        assertTrue(plan.getToolChain().contains("generate_sql"));
        assertTrue(plan.getToolChain().contains("validate_sql"));
    }

    @Test
    @DisplayName("日志分析路由到日志分析 Agent")
    void logAnalysisPlan() {
        AgentPlan plan = planFor(IntentType.LOG_ANALYSIS);
        assertEquals("LOG_ANALYSIS_AGENT", plan.getPrimaryAgent());
        assertTrue(plan.getToolChain().contains("query_operation_log"));
    }

    @Test
    @DisplayName("文件分析路由到文件分析 Agent")
    void fileAnalysisPlan() {
        AgentPlan plan = planFor(IntentType.FILE_ANALYSIS);
        assertEquals("FILE_ANALYSIS_AGENT", plan.getPrimaryAgent());
    }

    @Test
    @DisplayName("图表生成路由到图表 Agent")
    void chartGenerationPlan() {
        AgentPlan plan = planFor(IntentType.CHART_GENERATION);
        assertEquals("CHART_AGENT", plan.getPrimaryAgent());
    }

    @Test
    @DisplayName("通用帮助路由到通用 Agent，无协作 Agent")
    void generalHelpPlan() {
        AgentPlan plan = planFor(IntentType.GENERAL_HELP);
        assertEquals("GENERAL_AGENT", plan.getPrimaryAgent());
        assertTrue(plan.getCollaborationAgents().isEmpty());
    }

    @Test
    @DisplayName("每种意图都产出非空计划与主 Agent 名称")
    void allIntentsProduceValidPlan() {
        for (IntentType type : IntentType.values()) {
            AgentPlan plan = planFor(type);
            assertNotNull(plan);
            assertNotNull(plan.getPrimaryAgent());
            assertNotNull(plan.getPrimaryAgentName());
            assertNotNull(plan.getToolChain());
            assertFalse(plan.getToolChain().isEmpty());
        }
    }
}
