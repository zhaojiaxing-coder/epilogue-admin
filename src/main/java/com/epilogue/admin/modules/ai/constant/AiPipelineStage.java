package com.epilogue.admin.modules.ai.constant;

/**
 * AI 查询链路阶段及默认进度。
 *
 * @author epilogue
 */
public enum AiPipelineStage {
    /** 理解用户问题并准备意图识别。 */
    UNDERSTAND("UNDERSTAND", 6),
    /** 已完成意图识别。 */
    INTENT_RECOGNIZED("INTENT_RECOGNIZED", 12),
    /** 已完成 Agent 路由计划生成。 */
    AGENT_PLANNED("AGENT_PLANNED", 14),
    /** 问题信息不足，进入澄清式对话。 */
    CLARIFY("CLARIFY", 24),
    /** 查询精确缓存。 */
    CACHE_LOOKUP("CACHE_LOOKUP", 18),
    /** 查询语义相似缓存。 */
    SEMANTIC_LOOKUP("SEMANTIC_LOOKUP", 28),
    /** 缓存命中并准备返回。 */
    CACHE_HIT("CACHE_HIT", 90),
    /** 缓存未命中，进入实时生成链路。 */
    CACHE_MISS("CACHE_MISS", 36),
    /** 调用模型生成 SQL。 */
    GENERATE_SQL("GENERATE_SQL", 48),
    /** SQL 已生成，准备安全校验。 */
    SQL_GENERATED("SQL_GENERATED", 58),
    /** SQL 校验或执行失败，进入自动修复。 */
    REPAIR_SQL("REPAIR_SQL", 62),
    /** 在只读数据源执行 SQL。 */
    EXECUTE_SQL("EXECUTE_SQL", 66),
    /** SQL 执行完成，准备整理结果。 */
    SQL_EXECUTED("SQL_EXECUTED", 76),
    /** 生成数据洞察和追问建议。 */
    GENERATE_INSIGHT("GENERATE_INSIGHT", 84),
    /** 洞察生成完成，准备写缓存和历史。 */
    INSIGHT_GENERATED("INSIGHT_GENERATED", 92),
    /** 非 NL2SQL Agent 开始执行。 */
    AGENT_EXECUTE("AGENT_EXECUTE", 58),
    /** Agent 规则分析阶段。 */
    AGENT_ANALYZE("AGENT_ANALYZE", 70),
    /** Agent 链路完成。 */
    DONE("DONE", 96),
    /** 链路失败。 */
    ERROR("ERROR", 0);

    private final String code;
    private final int progress;

    AiPipelineStage(String code, int progress) {
        this.code = code;
        this.progress = progress;
    }

    public String code() {
        return code;
    }

    public int progress() {
        return progress;
    }
}
