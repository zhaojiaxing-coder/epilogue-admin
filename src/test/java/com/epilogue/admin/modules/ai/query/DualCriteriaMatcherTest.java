package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.query.structure.IntentSkeletonExtractor;
import com.epilogue.admin.modules.ai.query.structure.QuerySkeleton;
import com.epilogue.admin.modules.ai.query.structure.SqlSkeletonExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 双判据匹配算法核心测试。
 *
 * <p>本类是算法正确性的核心验收：陷阱对（语义相近但答案不同）必须判**不命中**，
 * 同义对（说法不同答案相同）应判**命中**。以此证明第二判据能抑制纯向量缓存的误命中。</p>
 */
class DualCriteriaMatcherTest {

    private DualCriteriaMatcher matcher;
    private final IntentSkeletonExtractor nlExtractor = new IntentSkeletonExtractor();
    private final SqlSkeletonExtractor sqlExtractor = new SqlSkeletonExtractor();

    @BeforeEach
    void setUp() {
        matcher = new DualCriteriaMatcher();
        // 纯单元测试无 Spring 注入，手动设置阈值与权重（与 application.yml 默认一致）
        matcher.setTheta2(0.6);
        matcher.setWeights(0.35, 0.45, 0.20);
    }

    @Test
    @DisplayName("陷阱对-状态：查已完成订单数 vs 缓存的已取消订单数 → 不命中")
    void trapStatusNotHit() {
        // 新查询 q（NL 侧抽取）
        QuerySkeleton q = nlExtractor.extract("查已完成的订单数").skeleton();
        // 缓存候选（其 SQL 已在写缓存时预解析）
        QuerySkeleton cand = sqlExtractor.extract(
                "SELECT COUNT(id) FROM biz_order WHERE status = '已取消'");
        // 即使向量相似度很高（模拟 0.95），结构不一致也应拦截
        assertFalse(matcher.isHit(0.95, q, cand),
                "已完成 vs 已取消 谓词不同，不应命中");
    }

    @Test
    @DisplayName("陷阱对-时间：本月 vs 上月 → 不命中")
    void trapTimeNotHit() {
        QuerySkeleton q = nlExtractor.extract("本月销售总额").skeleton();
        QuerySkeleton cand = sqlExtractor.extract(
                "SELECT SUM(amount) FROM biz_order WHERE create_time >= '2024-01-01' AND create_time < '2024-02-01'");
        // 缓存侧时间谓词与本月不同（此处候选为具体上月区间），结构谓词不一致
        // 注：q 侧时间为 range 标识，cand 侧为具体值，谓词集合不相交 → J_pred 低
        DualCriteriaMatcher.StructScore score = matcher.structConsistency(q, cand);
        assertFalse(score.pass(), "本月 vs 具体历史区间谓词不同，不应命中");
    }

    @Test
    @DisplayName("陷阱对-聚合：总金额(SUM) vs 订单数(COUNT) → 不命中")
    void trapAggregationNotHit() {
        QuerySkeleton q = nlExtractor.extract("订单总金额").skeleton();
        QuerySkeleton cand = sqlExtractor.extract("SELECT COUNT(id) FROM biz_order");
        assertFalse(matcher.isHit(0.9, q, cand), "SUM vs COUNT 聚合不同，不应命中");
    }

    @Test
    @DisplayName("陷阱对-过滤缺失：已完成订单数 vs 全部订单数 → 不命中")
    void trapMissingPredicateNotHit() {
        QuerySkeleton q = nlExtractor.extract("查已完成的订单数").skeleton();
        QuerySkeleton cand = sqlExtractor.extract("SELECT COUNT(id) FROM biz_order");
        assertFalse(matcher.isHit(0.95, q, cand),
                "一方有状态过滤、一方没有，答案不同，不应命中");
    }

    @Test
    @DisplayName("同义对：查已完成订单数 vs 缓存同义 SQL → 命中")
    void synonymHit() {
        QuerySkeleton q = nlExtractor.extract("有多少已完成的订单").skeleton();
        QuerySkeleton cand = sqlExtractor.extract(
                "SELECT COUNT(id) FROM biz_order WHERE status = '已完成'");
        assertTrue(matcher.isHit(0.9, q, cand), "同义查询结构一致，应命中");
    }

    @Test
    @DisplayName("J_pred：相同谓词得分 1，不同值得分下降")
    void predicateScore() {
        QuerySkeleton a = new QuerySkeleton();
        a.getPredicates().add("status|=|已完成");
        QuerySkeleton same = new QuerySkeleton();
        same.getPredicates().add("status|=|已完成");
        QuerySkeleton diff = new QuerySkeleton();
        diff.getPredicates().add("status|=|已取消");

        assertEquals(1.0, matcher.predicateConsistency(a.getPredicates(), same.getPredicates()), 1e-9);
        assertEquals(0.0, matcher.predicateConsistency(a.getPredicates(), diff.getPredicates()), 1e-9);
    }

    @Test
    @DisplayName("Jaccard 边界：双空集为 1")
    void jaccardEmpty() {
        assertEquals(1.0, matcher.jaccard(new java.util.HashSet<>(), new java.util.HashSet<>()), 1e-9);
    }
}
