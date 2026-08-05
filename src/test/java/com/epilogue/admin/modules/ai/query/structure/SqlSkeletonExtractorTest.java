package com.epilogue.admin.modules.ai.query.structure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SQL 结构抽取器测试（候选侧）。
 */
class SqlSkeletonExtractorTest {

    private final SqlSkeletonExtractor extractor = new SqlSkeletonExtractor();

    @Test
    @DisplayName("抽取聚合、表、过滤谓词")
    void extractAggAndPredicate() {
        QuerySkeleton sk = extractor.extract(
                "SELECT COUNT(id) FROM biz_order WHERE status = '已完成' LIMIT 500");
        assertTrue(sk.getTables().contains("biz_order"));
        assertTrue(sk.getAggregations().stream().anyMatch(a -> a.startsWith("COUNT")));
        assertTrue(sk.getPredicates().contains("status|=|已完成"));
    }

    @Test
    @DisplayName("陷阱对：不同状态值抽出不同谓词")
    void trapPairDifferentPredicate() {
        QuerySkeleton done = extractor.extract("SELECT COUNT(id) FROM biz_order WHERE status = '已完成'");
        QuerySkeleton canceled = extractor.extract("SELECT COUNT(id) FROM biz_order WHERE status = '已取消'");
        assertNotEquals(done.getPredicates(), canceled.getPredicates());
    }

    @Test
    @DisplayName("抽取 GROUP BY 维度")
    void extractGroupBy() {
        QuerySkeleton sk = extractor.extract(
                "SELECT category, SUM(amount) FROM biz_order GROUP BY category");
        assertTrue(sk.getGroupBy().contains("category"));
        assertTrue(sk.getAggregations().stream().anyMatch(a -> a.contains("SUM")));
    }

    @Test
    @DisplayName("非法 SQL 返回非 null 空骨架，不抛异常")
    void malformedSqlSafe() {
        QuerySkeleton sk = extractor.extract("not a sql");
        assertNotNull(sk);
    }
}
