package com.epilogue.admin.modules.ai.infrastructure.intent;

/**
 * 后台管理场景下的 AI 任务意图类型。
 *
 * @author epilogue
 */
public enum IntentType {

    DATA_QUERY("数据查询", "NL2SQL_AGENT"),
    LOG_ANALYSIS("日志分析", "LOG_ANALYSIS_AGENT"),
    FILE_ANALYSIS("文件分析", "FILE_ANALYSIS_AGENT"),
    CHART_GENERATION("图表生成", "CHART_AGENT"),
    GENERAL_HELP("通用帮助", "GENERAL_AGENT");

    private final String label;
    private final String targetAgent;

    IntentType(String label, String targetAgent) {
        this.label = label;
        this.targetAgent = targetAgent;
    }

    public String getLabel() {
        return label;
    }

    public String getTargetAgent() {
        return targetAgent;
    }
}
