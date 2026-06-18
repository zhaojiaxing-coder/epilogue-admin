package com.epilogue.admin.modules.ai.infrastructure;

import org.springframework.stereotype.Component;

/**
 * 图表类型智能推断器 — 基于 SQL 关键词自动推荐可视化类型
 *
 * @author epilogue
 */
@Component
public class ChartTypeDetector {

    /**
     * 根据 SQL 语句推断最佳图表类型
     */
    public String detect(String sql) {
        if (sql == null || sql.isBlank()) {
            return "TABLE";
        }
        String upper = sql.toUpperCase();

        boolean hasGroupBy = upper.contains("GROUP BY");
        boolean hasCount = upper.contains("COUNT(");
        boolean hasSum = upper.contains("SUM(");
        boolean hasAvg = upper.contains("AVG(");
        boolean hasDateField = upper.contains("DATE") || upper.contains("CREATE_TIME")
                            || upper.contains("UPDATE_TIME");

        // 时间趋势 + GROUP BY → 折线图
        if (hasGroupBy && hasDateField) {
            return "LINE";
        }

        // GROUP BY + 聚合 → 柱状图
        if (hasGroupBy && (hasCount || hasSum || hasAvg)) {
            return "BAR";
        }

        // 单列占比（如 COUNT 无 GROUP BY，或单一聚合） → 饼图
        if ((hasCount || hasSum) && !hasGroupBy) {
            return "PIE";
        }

        // 默认表格
        return "TABLE";
    }
}
