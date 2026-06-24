package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.constant.AiChartType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChartTypeDetectorTest {

    private final ChartTypeDetector detector = new ChartTypeDetector();

    @Test
    @DisplayName("时间列加数值列推荐折线图")
    void detectLineByResultSet() {
        String chartType = detector.detect(
                "SELECT date, SUM(amount) total_amount FROM table_data GROUP BY date",
                List.of("date", "total_amount"),
                List.of(Map.of("date", "2024-01-01", "total_amount", 100))
        );

        assertEquals(AiChartType.LINE.code(), chartType);
    }

    @Test
    @DisplayName("分类列加数值列推荐柱状图")
    void detectBarByResultSet() {
        String chartType = detector.detect(
                "SELECT category, SUM(amount) total_amount FROM table_data GROUP BY category",
                List.of("category", "total_amount"),
                List.of(Map.of("category", "科技", "total_amount", 100))
        );

        assertEquals(AiChartType.BAR.code(), chartType);
    }

    @Test
    @DisplayName("占比字段推荐饼图")
    void detectPieByRatioColumn() {
        String chartType = detector.detect(
                "SELECT category, SUM(amount) amount_ratio FROM table_data GROUP BY category",
                List.of("category", "amount_ratio"),
                List.of(Map.of("category", "科技", "amount_ratio", 0.4))
        );

        assertEquals(AiChartType.PIE.code(), chartType);
    }

    @Test
    @DisplayName("只有数值列时回退表格")
    void fallbackTableWhenNoLabelColumn() {
        String chartType = detector.detect(
                "SELECT COUNT(id) total_count, SUM(amount) total_amount FROM table_data",
                List.of("total_count", "total_amount"),
                List.of(Map.of("total_count", 10, "total_amount", 1000))
        );

        assertEquals(AiChartType.TABLE.code(), chartType);
    }
}
