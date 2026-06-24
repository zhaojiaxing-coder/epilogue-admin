package com.epilogue.admin.modules.ai.query;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 澄清式对话判断器。
 *
 * <p>用确定性规则识别范围、指标或对象明显不完整的问题，避免不必要的 LLM 调用。</p>
 *
 * @author epilogue
 */
@Component
public class ClarificationAdvisor {

    private static final List<String> VAGUE_PATTERNS = List.of(
            "最近怎么样", "数据怎么样", "情况怎么样", "分析一下", "看一下数据", "看看数据", "最近的数据"
    );

    private static final List<String> TIME_WORDS = List.of(
            "最近", "近期", "上个月", "本月", "本周", "今天", "昨天", "近7天", "近 7 天", "近30天", "近 30 天"
    );

    private static final List<String> METRIC_WORDS = List.of(
            "数量", "总数", "金额", "平均", "最大", "最小", "占比", "分布", "排行", "趋势", "失败", "成功", "耗时"
    );

    public Optional<ClarificationResult> advise(String question, IntentResult intent) {
        if (question == null || question.isBlank() || intent == null) {
            return Optional.empty();
        }
        String normalized = question.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
        if (!isDataLikeIntent(intent)) {
            return Optional.empty();
        }
        if (isVagueQuestion(normalized)) {
            return Optional.of(defaultClarification());
        }
        if (mentionsTimeOnly(normalized)) {
            return Optional.of(new ClarificationResult(
                    "你想查看哪个指标在该时间范围内的变化？",
                    List.of("查看数据总量趋势", "查看金额趋势", "查看失败操作日志趋势")
            ));
        }
        return Optional.empty();
    }

    private boolean isDataLikeIntent(IntentResult intent) {
        String type = intent.getIntentType();
        return IntentType.DATA_QUERY.name().equals(type) || IntentType.CHART_GENERATION.name().equals(type);
    }

    private boolean isVagueQuestion(String normalized) {
        return VAGUE_PATTERNS.stream().anyMatch(normalized::contains);
    }

    private boolean mentionsTimeOnly(String normalized) {
        boolean hasTime = TIME_WORDS.stream()
                .map(word -> word.toLowerCase(Locale.ROOT).replaceAll("\\s+", ""))
                .anyMatch(normalized::contains);
        boolean hasMetric = METRIC_WORDS.stream().anyMatch(normalized::contains);
        return hasTime && !hasMetric && normalized.length() <= 12;
    }

    private ClarificationResult defaultClarification() {
        return new ClarificationResult(
                "你想优先分析哪个方向？",
                List.of("按分类统计金额总和", "查看最近 30 天数据趋势", "查看最近失败的操作日志")
        );
    }
}
