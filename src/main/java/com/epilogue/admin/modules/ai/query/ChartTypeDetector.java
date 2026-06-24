package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.constant.AiChartType;
import org.springframework.stereotype.Component;

import java.time.temporal.TemporalAccessor;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 图表类型智能推断器 — 结合结果集结构与 SQL 语义推荐可视化类型。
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

    /**
     * 根据 SQL 和结果集结构推断最佳图表类型。
     */
    public String detect(String sql, List<String> columns, List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty() || columns == null || columns.size() < 2) {
            return AiChartType.TABLE.code();
        }
        String timeColumn = firstTimeColumn(columns, rows);
        String numericColumn = firstNumericColumn(columns, rows);
        String labelColumn = firstLabelColumn(columns, rows, numericColumn);
        if (numericColumn == null || labelColumn == null) {
            return AiChartType.TABLE.code();
        }
        if (timeColumn != null) {
            return AiChartType.LINE.code();
        }
        if (isRatioLike(columns) && rows.size() <= 8) {
            return AiChartType.PIE.code();
        }
        String sqlType = detect(sql);
        if (AiChartType.PIE.code().equals(sqlType) && rows.size() <= 8) {
            return AiChartType.PIE.code();
        }
        return AiChartType.BAR.code();
    }

    private String firstNumericColumn(List<String> columns, List<Map<String, Object>> rows) {
        for (String column : columns) {
            long numericCount = rows.stream()
                    .map(row -> row.get(column))
                    .filter(this::isNumeric)
                    .count();
            if (numericCount > 0 && numericCount >= Math.max(1, rows.size() / 2)) {
                return column;
            }
        }
        return null;
    }

    private String firstLabelColumn(List<String> columns, List<Map<String, Object>> rows, String numericColumn) {
        for (String column : columns) {
            if (!column.equals(numericColumn) && hasNonNumericValue(column, rows)) {
                return column;
            }
        }
        return null;
    }

    private String firstTimeColumn(List<String> columns, List<Map<String, Object>> rows) {
        for (String column : columns) {
            String normalized = column.toLowerCase(Locale.ROOT);
            if (normalized.contains("date") || normalized.contains("time") || normalized.contains("month")
                    || normalized.contains("day") || normalized.contains("日期") || normalized.contains("时间")) {
                return column;
            }
            boolean hasTemporalValue = rows.stream()
                    .map(row -> row.get(column))
                    .anyMatch(value -> value instanceof java.util.Date || value instanceof TemporalAccessor);
            if (hasTemporalValue) {
                return column;
            }
        }
        return null;
    }

    private boolean isRatioLike(List<String> columns) {
        return columns.stream()
                .map(column -> column.toLowerCase(Locale.ROOT))
                .anyMatch(column -> column.contains("ratio") || column.contains("rate")
                        || column.contains("percent") || column.contains("占比") || column.contains("比例"));
    }

    private boolean hasNonNumericValue(String column, List<Map<String, Object>> rows) {
        return rows.stream()
                .map(row -> row.get(column))
                .anyMatch(value -> value != null && !isNumeric(value));
    }

    private boolean isNumeric(Object value) {
        if (value instanceof Number) {
            return true;
        }
        if (value == null) {
            return false;
        }
        try {
            Double.parseDouble(String.valueOf(value));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
