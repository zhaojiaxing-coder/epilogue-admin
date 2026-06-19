package com.epilogue.admin.modules.ai.query;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 轻量级 Agent 编排计划。
 *
 * <p>用于描述一次 AI 请求由哪个主 Agent 承接、协作 Agent 有哪些、需要调用哪些工具。</p>
 *
 * @author epilogue
 */
@Getter
public class AgentPlan implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String primaryAgent;
    private final String primaryAgentName;
    private final List<String> collaborationAgents;
    private final List<String> toolChain;
    private final String strategy;

    private AgentPlan(String primaryAgent, String primaryAgentName,
                      List<String> collaborationAgents, List<String> toolChain,
                      String strategy) {
        this.primaryAgent = primaryAgent;
        this.primaryAgentName = primaryAgentName;
        this.collaborationAgents = collaborationAgents;
        this.toolChain = toolChain;
        this.strategy = strategy;
    }

    public static AgentPlan of(String primaryAgent, String primaryAgentName,
                               List<String> collaborationAgents, List<String> toolChain,
                               String strategy) {
        return new AgentPlan(primaryAgent, primaryAgentName, collaborationAgents, toolChain, strategy);
    }
}
