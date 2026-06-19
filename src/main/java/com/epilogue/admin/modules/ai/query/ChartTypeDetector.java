package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.constant.AiChartType;
import org.springframework.stereotype.Component;

/**
 * 图表类型智能推断器 — 基于 SQL 关键词自动推荐可视化类型
 *
 * @author epilogue
 */
@Component
public class ChartTypeDetector {

    /** SQL 分组关键字：有分组才适合做分类或趋势聚合。 */
    private static final String GROUP_BY_KEYWORD = "GROUP BY";
    /** 计数聚合函数。 */
    private static final String COUNT_FUNCTION = "COUNT(";
    /** 求和聚合函数。 */
    private static final String SUM_FUNCTION = "SUM(";
    /** 均值聚合函数。 */
    private static final String AVG_FUNCTION = "AVG(";
    /** 通用日期字段/函数关键词。 */
    private static final String DATE_KEYWORD = "DATE";
    /** 创建时间字段，常用于趋势分析。 */
    private static final String CREATE_TIME_FIELD = "CREATE_TIME";
    /** 更新时间字段，常用于趋势分析。 */
    private static final String UPDATE_TIME_FIELD = "UPDATE_TIME";

    /**
     * 根据 SQL 语句推断最佳图表类型
     */
    public String detect(String sql) {
        if (sql == null || sql.isBlank()) {
            return AiChartType.TABLE.code();
        }
        String upper = sql.toUpperCase();

        boolean hasGroupBy = upper.contains(GROUP_BY_KEYWORD);
        boolean hasCount = upper.contains(COUNT_FUNCTION);
        boolean hasSum = upper.contains(SUM_FUNCTION);
        boolean hasAvg = upper.contains(AVG_FUNCTION);
        boolean hasDateField = upper.contains(DATE_KEYWORD) || upper.contains(CREATE_TIME_FIELD)
                            || upper.contains(UPDATE_TIME_FIELD);

        // 时间趋势 + GROUP BY → 折线图
        if (hasGroupBy && hasDateField) {
            return AiChartType.LINE.code();
        }

        // GROUP BY + 聚合 → 柱状图
        if (hasGroupBy && (hasCount || hasSum || hasAvg)) {
            return AiChartType.BAR.code();
        }

        // 单列占比（如 COUNT 无 GROUP BY，或单一聚合） → 饼图
        if ((hasCount || hasSum) && !hasGroupBy) {
            return AiChartType.PIE.code();
        }

        // 默认表格
        return AiChartType.TABLE.code();
    }
}
