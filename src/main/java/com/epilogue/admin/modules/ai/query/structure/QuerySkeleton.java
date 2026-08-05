package com.epilogue.admin.modules.ai.query.structure;

import java.io.Serial;
import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 查询结构指纹（Query Skeleton）。
 *
 * <p>双判据语义缓存匹配算法中，判据二（结构/实体一致性校验）比较的对象。
 * 它不是完整可执行 SQL，只是足以区分"语义相近但答案不同"查询的结构要素集合：
 * 涉及的表、投影列、聚合、分组维度、过滤谓词、时间范围。信息量远小于完整 SQL，
 * 因而可由本地词典+规则从自然语言抽取（q 侧），也可由 JSqlParser 从 SQL 解析（候选侧）。</p>
 *
 * <p>该对象可序列化为 JSON 随缓存条目一并存储（候选侧结构预解析），判定期只读不再解析。</p>
 *
 * @author epilogue
 */
public class QuerySkeleton implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 涉及的表名（小写规范化）。 */
    private Set<String> tables = new LinkedHashSet<>();

    /** 投影/引用的列名（小写规范化，不含聚合包裹）。 */
    private Set<String> columns = new LinkedHashSet<>();

    /** 聚合函数标识，形如 "COUNT" / "SUM(amount)" / "AVG(amount)"（大写）。 */
    private Set<String> aggregations = new LinkedHashSet<>();

    /** GROUP BY 维度列（小写规范化）。 */
    private Set<String> groupBy = new LinkedHashSet<>();

    /** 过滤谓词，规范化为 "列|运算符|值" 字符串（如 "status|=|已完成"）。 */
    private Set<String> predicates = new LinkedHashSet<>();

    /** 归一化时间范围标识（如 "create_time:this_month"），无则为空。 */
    private String timeRange = "";

    public QuerySkeleton() {
    }

    // ---------- getter / setter ----------

    public Set<String> getTables() {
        return tables;
    }

    public void setTables(Set<String> tables) {
        this.tables = tables == null ? new LinkedHashSet<>() : tables;
    }

    public Set<String> getColumns() {
        return columns;
    }

    public void setColumns(Set<String> columns) {
        this.columns = columns == null ? new LinkedHashSet<>() : columns;
    }

    public Set<String> getAggregations() {
        return aggregations;
    }

    public void setAggregations(Set<String> aggregations) {
        this.aggregations = aggregations == null ? new LinkedHashSet<>() : aggregations;
    }

    public Set<String> getGroupBy() {
        return groupBy;
    }

    public void setGroupBy(Set<String> groupBy) {
        this.groupBy = groupBy == null ? new LinkedHashSet<>() : groupBy;
    }

    public Set<String> getPredicates() {
        return predicates;
    }

    public void setPredicates(Set<String> predicates) {
        this.predicates = predicates == null ? new LinkedHashSet<>() : predicates;
    }

    public String getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(String timeRange) {
        this.timeRange = timeRange == null ? "" : timeRange;
    }

    // ---------- 便捷方法 ----------

    /**
     * 实体集合 E(·)：判据二 J_ent 的比较对象 = 表 ∪ 列 ∪ 聚合 ∪ 分组列。
     */
    public Set<String> entitySet() {
        Set<String> e = new LinkedHashSet<>();
        e.addAll(tables);
        e.addAll(columns);
        e.addAll(aggregations);
        e.addAll(groupBy);
        return e;
    }

    /**
     * 是否为空骨架（抽取失败/无有效结构信息）。
     */
    public boolean isEmpty() {
        return tables.isEmpty() && columns.isEmpty() && aggregations.isEmpty()
                && groupBy.isEmpty() && predicates.isEmpty() && (timeRange == null || timeRange.isBlank());
    }
}
