package com.epilogue.admin.modules.ai.query.structure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 自然语言结构抽取器测试（查询侧，零 LLM）。
 */
class IntentSkeletonExtractorTest {

    private final IntentSkeletonExtractor extractor = new IntentSkeletonExtractor();

    @Test
    @DisplayName("陷阱对：已完成 vs 已取消 抽出不同的 status 谓词")
    void trapPairStatus() {
        IntentSkeletonExtractor.Result done = extractor.extract("查已完成的订单数");
        IntentSkeletonExtractor.Result canceled = extractor.extract("查已取消的订单数");
        assertTrue(done.skeleton().getPredicates().contains("status|=|已完成"));
        assertTrue(canceled.skeleton().getPredicates().contains("status|=|已取消"));
        assertNotEquals(done.skeleton().getPredicates(), canceled.skeleton().getPredicates());
    }

    @Test
    @DisplayName("陷阱对：本月 vs 上月 抽出不同时间范围")
    void trapPairTime() {
        IntentSkeletonExtractor.Result thisM = extractor.extract("本月销售总额");
        IntentSkeletonExtractor.Result lastM = extractor.extract("上月销售总额");
        assertNotEquals(thisM.skeleton().getTimeRange(), lastM.skeleton().getTimeRange());
    }

    @Test
    @DisplayName("聚合词识别：总额→SUM(amount)，数量→COUNT")
    void aggregationRecognition() {
        QuerySkeleton sum = extractor.extract("上月销售总额").skeleton();
        assertTrue(sum.getAggregations().stream().anyMatch(a -> a.contains("SUM")));

        QuerySkeleton cnt = extractor.extract("有多少订单").skeleton();
        assertTrue(cnt.getAggregations().contains("COUNT"));
    }

    @Test
    @DisplayName("聚合陷阱：总额(SUM) vs 平均(AVG) 聚合不同")
    void trapPairAggregation() {
        QuerySkeleton sum = extractor.extract("订单总金额").skeleton();
        QuerySkeleton avg = extractor.extract("订单平均金额").skeleton();
        assertNotEquals(sum.getAggregations(), avg.getAggregations());
    }

    @Test
    @DisplayName("分组维度识别：各分类→GROUP BY category")
    void groupByRecognition() {
        QuerySkeleton sk = extractor.extract("各分类的订单数量").skeleton();
        assertTrue(sk.getGroupBy().contains("category"));
    }

    @Test
    @DisplayName("空输入置信度为 0")
    void emptyLowConfidence() {
        assertEquals(0.0, extractor.extract("").confidence());
    }

    @Test
    @DisplayName("有效结构信号时置信度较高")
    void strongSignalConfidence() {
        assertTrue(extractor.extract("查已完成的订单数").confidence() >= 0.6);
    }
}
