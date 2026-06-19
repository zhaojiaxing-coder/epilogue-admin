package com.epilogue.admin.modules.ai.constant;

/**
 * 前端支持的 AI 推荐图表类型。
 *
 * @author epilogue
 */
public enum AiChartType {
    /** 表格：默认展示方式，适合明细类或无法确定维度的数据。 */
    TABLE,
    /** 折线图：适合按时间维度聚合后的趋势数据。 */
    LINE,
    /** 柱状图：适合分类维度上的计数、求和、均值对比。 */
    BAR,
    /** 饼图：适合单一聚合值或占比类数据。 */
    PIE;

    public String code() {
        return name();
    }
}
