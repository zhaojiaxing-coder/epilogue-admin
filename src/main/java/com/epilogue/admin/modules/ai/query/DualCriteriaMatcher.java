package com.epilogue.admin.modules.ai.query;

import com.epilogue.admin.modules.ai.query.structure.QuerySkeleton;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * 双判据语义缓存匹配算法核心。
 *
 * <p>判据一（向量相似度召回）由调用方完成；本组件实现判据二——SQL 结构/实体一致性校验，
 * 并给出双判据融合判定。核心思想是解耦"召回"与"精确校验"：向量相似度宽松召回保证不漏，
 * 结构一致性精确校验滤除"语义相近但答案不同"的误命中。</p>
 *
 * <p>结构一致性综合分 S_struct = α·J_ent + β·J_pred + γ·J_ast，
 * 命中条件为 sim ≥ θ1 且 S_struct ≥ θ2。阈值与权重可配置，便于实验标定与消融。</p>
 *
 * @author epilogue
 */
@Component
public class DualCriteriaMatcher {

    @Value("${ai.nl2sql.cache.dual.theta2:0.6}")
    private double theta2;

    @Value("${ai.nl2sql.cache.dual.alpha:0.35}")
    private double alpha;

    @Value("${ai.nl2sql.cache.dual.beta:0.45}")
    private double beta;

    @Value("${ai.nl2sql.cache.dual.gamma:0.20}")
    private double gamma;

    /**
     * 结构校验明细（便于实验记录与调试）。
     */
    public record StructScore(double jEnt, double jPred, double jAst, double sStruct, boolean pass) {
    }

    /**
     * 判据二：计算查询骨架与候选骨架的结构一致性综合分。
     *
     * @param q 查询侧骨架
     * @param cand 候选侧骨架
     * @return 结构评分明细
     */
    public StructScore structConsistency(QuerySkeleton q, QuerySkeleton cand) {
        double jEnt = jaccard(q.entitySet(), cand.entitySet());
        double jPred = predicateConsistency(q.getPredicates(), cand.getPredicates());
        double jAst = astSimilarity(q, cand);
        double s = alpha * jEnt + beta * jPred + gamma * jAst;
        // 判定 = 综合分达标 且 判别性要素无硬冲突。
        // 加权平均擅长处理"部分差异"的灰度，但对"答案由聚合∧过滤∧分组共同决定"的合取语义不够：
        // 三项一致、仅聚合不同（如 SUM vs COUNT）仍可能得高分。故叠加硬冲突否决。
        boolean pass = s >= theta2 && !hasHardConflict(q, cand);
        return new StructScore(jEnt, jPred, jAst, s, pass);
    }

    /**
     * 判别性要素硬冲突：聚合、分组维度、过滤谓词三者中，
     * 任一在双方都非空却完全不相交，即认为查询答案必不同，直接否决命中。
     */
    private boolean hasHardConflict(QuerySkeleton q, QuerySkeleton cand) {
        return disjointNonEmpty(q.getAggregations(), cand.getAggregations())
                || disjointNonEmpty(q.getGroupBy(), cand.getGroupBy())
                || disjointNonEmpty(q.getPredicates(), cand.getPredicates())
                // 一方带过滤、另一方不带（如「已完成订单数」vs「订单数」）时，答案必然不同。
                || predicatesPresenceMismatch(q, cand);
    }

    /** 过滤谓词一方为空、另一方非空 → 硬冲突。 */
    private boolean predicatesPresenceMismatch(QuerySkeleton q, QuerySkeleton cand) {
        return q.getPredicates().isEmpty() != cand.getPredicates().isEmpty();
    }

    /** 两集合都非空且交集为空 → 冲突。 */
    private boolean disjointNonEmpty(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        return inter.isEmpty();
    }

    /**
     * 双判据融合判定：向量相似度已达召回阈值的前提下，再要求结构一致性达标。
     *
     * @param vectorSim 判据一向量相似度（已 ≥ θ1）
     * @param q 查询侧骨架
     * @param cand 候选侧骨架
     * @return 是否命中
     */
    public boolean isHit(double vectorSim, QuerySkeleton q, QuerySkeleton cand) {
        return structConsistency(q, cand).pass();
    }

    // ---------- 子判据 ----------

    /** J_ent：实体集合 Jaccard 相似度。 */
    double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 1.0;
        }
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0.0 : (double) inter.size() / union.size();
    }

    /**
     * J_pred：过滤谓词一致性。谓词以 "列|运算符|值" 规范化，
     * "status|=|已完成" 与 "status|=|已取消" 不相等，从而在陷阱对上显著降低得分。
     * 双方都无谓词时视为一致（1.0）。
     */
    double predicateConsistency(Set<String> a, Set<String> b) {
        return jaccard(a, b);
    }

    /**
     * J_ast：结构相似度近似。基于骨架各结构维度（表/聚合/分组/是否有过滤）的匹配度，
     * 作为树编辑距离的轻量近似（本科毕设可接受，避免引入完整 AST 树编辑距离依赖）。
     */
    double astSimilarity(QuerySkeleton q, QuerySkeleton cand) {
        double tableSim = jaccard(q.getTables(), cand.getTables());
        double aggSim = jaccard(q.getAggregations(), cand.getAggregations());
        double groupSim = jaccard(q.getGroupBy(), cand.getGroupBy());
        boolean qHasFilter = !q.getPredicates().isEmpty();
        boolean cHasFilter = !cand.getPredicates().isEmpty();
        double filterShapeSim = (qHasFilter == cHasFilter) ? 1.0 : 0.0;
        return 0.3 * tableSim + 0.3 * aggSim + 0.2 * groupSim + 0.2 * filterShapeSim;
    }

    // ---------- 供实验读取当前参数 ----------
    public double getTheta2() {
        return theta2;
    }

    public void setTheta2(double theta2) {
        this.theta2 = theta2;
    }

    public void setWeights(double alpha, double beta, double gamma) {
        this.alpha = alpha;
        this.beta = beta;
        this.gamma = gamma;
    }
}
