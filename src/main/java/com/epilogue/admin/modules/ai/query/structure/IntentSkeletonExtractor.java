package com.epilogue.admin.modules.ai.query.structure;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 查询侧结构抽取器：从自然语言查询 q 本地抽取 {@link QuerySkeleton}（**零 LLM**）。
 *
 * <p>这是双判据算法"防循环"设计的关键——判据二需要 q 的预期结构，但绝不能调用生成 SQL 的
 * 大模型（否则命中判定即产生 LLM 成本，降本归零）。本抽取器仅用 {@link QuerySemanticDictionary}
 * 词典 + 字符串匹配完成，本地毫秒级、零 API。</p>
 *
 * <p>返回 {@link Result}，含抽取到的骨架与置信度；置信度过低时上层应降级为仅判据一。</p>
 *
 * @author epilogue
 */
@Component
public class IntentSkeletonExtractor {

    /**
     * 抽取结果：结构骨架 + 抽取置信度 [0,1]。
     */
    public record Result(QuerySkeleton skeleton, double confidence) {
    }

    /**
     * 从自然语言查询抽取结构骨架。全程本地、不调用任何生成模型。
     */
    public Result extract(String question) {
        QuerySkeleton sk = new QuerySkeleton();
        if (question == null || question.isBlank()) {
            return new Result(sk, 0.0);
        }
        String q = QuerySemanticDictionary.normalize(question);
        int signals = 0; // 命中的结构信号数，用于估计置信度

        // 1. 枚举值消歧（关键：已完成 vs 已取消 落到 status 的不同取值）→ 谓词
        for (Map.Entry<String, String[]> e : QuerySemanticDictionary.ENUM_WORDS.entrySet()) {
            if (q.contains(QuerySemanticDictionary.normalize(e.getKey()))) {
                String col = e.getValue()[0];
                String val = e.getValue()[1];
                sk.getPredicates().add(col + "|=|" + val);
                sk.getColumns().add(col);
                signals++;
            }
        }

        // 2. 时间范围
        for (Map.Entry<String, String> e : QuerySemanticDictionary.TIME_WORDS.entrySet()) {
            if (q.contains(QuerySemanticDictionary.normalize(e.getKey()))) {
                sk.setTimeRange("create_time:" + e.getValue());
                sk.getPredicates().add("create_time|range|" + e.getValue());
                signals++;
                break; // 取第一个命中的时间词
            }
        }

        // 3. 聚合词 → 聚合函数（结合列词确定聚合目标）
        String aggFunc = null;
        for (Map.Entry<String, String> e : QuerySemanticDictionary.AGGREGATION_WORDS.entrySet()) {
            if (q.contains(QuerySemanticDictionary.normalize(e.getKey()))) {
                aggFunc = e.getValue();
                signals++;
                break;
            }
        }

        // 4. 字段词 → 列
        String targetCol = null;
        for (Map.Entry<String, String> e : QuerySemanticDictionary.COLUMN_WORDS.entrySet()) {
            if (q.contains(QuerySemanticDictionary.normalize(e.getKey()))) {
                sk.getColumns().add(e.getValue());
                if (targetCol == null) {
                    targetCol = e.getValue();
                }
                signals++;
            }
        }

        // 组装聚合：COUNT 通常无目标列（COUNT(*)），SUM/AVG/MAX/MIN 绑定数值列
        if (aggFunc != null) {
            if ("COUNT".equals(aggFunc)) {
                sk.getAggregations().add("COUNT");
            } else {
                String numCol = pickNumericColumn(sk, targetCol);
                sk.getAggregations().add(numCol == null ? aggFunc : aggFunc + "(" + numCol + ")");
            }
        }

        // 5. 分组维度：出现"各/按 XX"且 XX 是已识别的维度列
        for (String trigger : QuerySemanticDictionary.GROUP_TRIGGERS) {
            int idx = q.indexOf(QuerySemanticDictionary.normalize(trigger));
            if (idx >= 0) {
                for (Map.Entry<String, String> e : QuerySemanticDictionary.COLUMN_WORDS.entrySet()) {
                    // 触发词之后出现的维度词作为分组列
                    int cidx = q.indexOf(QuerySemanticDictionary.normalize(e.getKey()), idx);
                    if (cidx >= 0 && isDimension(e.getValue())) {
                        sk.getGroupBy().add(e.getValue());
                        sk.getColumns().add(e.getValue());
                        signals++;
                    }
                }
                break;
            }
        }

        // 6. 兜底表名
        sk.getTables().add(QuerySemanticDictionary.DEFAULT_TABLE);

        double confidence = estimateConfidence(sk, signals);
        return new Result(sk, confidence);
    }

    /** 选择聚合目标数值列：优先显式命中的数值列，否则默认 amount。 */
    private String pickNumericColumn(QuerySkeleton sk, String targetCol) {
        if ("amount".equals(targetCol) || "quantity".equals(targetCol)) {
            return targetCol;
        }
        if (sk.getColumns().contains("amount")) {
            return "amount";
        }
        if (sk.getColumns().contains("quantity")) {
            return "quantity";
        }
        return "amount"; // 业务默认聚合金额
    }

    private boolean isDimension(String col) {
        return "category".equals(col) || "region".equals(col) || "status".equals(col) || "channel".equals(col);
    }

    /**
     * 置信度估计：有聚合或谓词等强结构信号则高；仅识别到表名兜底则低。
     */
    private double estimateConfidence(QuerySkeleton sk, int signals) {
        if (signals == 0) {
            return 0.2; // 仅兜底表名，几乎无结构信息 → 触发降级
        }
        boolean hasStrong = !sk.getAggregations().isEmpty() || !sk.getPredicates().isEmpty();
        double base = hasStrong ? 0.7 : 0.5;
        return Math.min(0.95, base + 0.06 * (signals - 1));
    }
}
