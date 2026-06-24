package com.epilogue.admin.modules.ai.constant;

/**
 * AI 查询结果来源/缓存层级。
 *
 * @author epilogue
 */
public enum AiCacheLevel {
    /** 精确缓存命中：自然语言问题 hash 完全一致。 */
    EXACT,
    /** 语义缓存命中：通过向量相似度复用历史查询结果。 */
    SEMANTIC,
    /** 实时 LLM 生成：缓存未命中后调用模型生成 SQL。 */
    LLM,
    /** 规则 Agent 直出：日志分析、通用帮助等不走 NL2SQL 的链路。 */
    AGENT,
    /** 澄清式对话：问题信息不足，系统返回候选追问而不执行 SQL。 */
    CLARIFICATION;

    public String code() {
        return name();
    }
}
