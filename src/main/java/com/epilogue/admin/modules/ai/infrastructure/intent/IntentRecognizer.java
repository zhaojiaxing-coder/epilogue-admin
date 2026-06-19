package com.epilogue.admin.modules.ai.infrastructure.intent;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * 多级意图识别器。
 *
 * <p>第一阶段采用规则 + 关键词打分，避免额外 LLM 调用成本；后续可以接入 LLM 分类器或 RAG 上下文。</p>
 *
 * @author epilogue
 */
@Component
public class IntentRecognizer {

    private static final List<String> LOG_KEYWORDS = List.of(
            "日志", "操作记录", "失败", "异常", "报错", "错误", "接口", "耗时", "trace", "traceid", "log", "error", "exception"
    );

    private static final List<String> FILE_KEYWORDS = List.of(
            "文件", "上传", "下载", "附件", "图片", "文档", "解析", "识别文件", "file", "upload", "download"
    );

    private static final List<String> CHART_KEYWORDS = List.of(
            "图", "图表", "趋势", "柱状", "折线", "饼图", "可视化", "看板", "chart", "visual", "dashboard"
    );

    private static final List<String> DATA_KEYWORDS = List.of(
            "查询", "统计", "多少", "总数", "数量", "金额", "分类", "列表", "排行", "分布", "占比", "平均", "最大", "最小",
            "select", "count", "sum", "avg", "rank"
    );

    public IntentResult recognize(String question) {
        if (question == null || question.isBlank()) {
            return IntentResult.of(IntentType.GENERAL_HELP, 0.5, "输入为空，降级为通用帮助意图");
        }

        String normalized = question.toLowerCase(Locale.ROOT);
        int logScore = score(normalized, LOG_KEYWORDS);
        int fileScore = score(normalized, FILE_KEYWORDS);
        int chartScore = score(normalized, CHART_KEYWORDS);
        int dataScore = score(normalized, DATA_KEYWORDS);

        if (logScore >= 2 && logScore >= dataScore) {
            return IntentResult.of(IntentType.LOG_ANALYSIS, confidence(logScore), "命中日志/异常/接口失败等关键词，适合路由到日志分析智能体");
        }
        if (fileScore >= 2 && fileScore > dataScore) {
            return IntentResult.of(IntentType.FILE_ANALYSIS, confidence(fileScore), "命中文件/上传/附件等关键词，适合路由到文件分析智能体");
        }
        if (chartScore >= 2 && dataScore <= 1) {
            return IntentResult.of(IntentType.CHART_GENERATION, confidence(chartScore), "命中图表/趋势/可视化等关键词，适合路由到图表智能体");
        }
        if (dataScore > 0 || chartScore > 0 || logScore > 0 || fileScore > 0) {
            double confidence = confidence(Math.max(Math.max(dataScore, chartScore), Math.max(logScore, fileScore)));
            return IntentResult.of(IntentType.DATA_QUERY, confidence, "问题包含统计、查询或业务数据描述，优先按数据查询处理");
        }
        return IntentResult.of(IntentType.GENERAL_HELP, 0.55, "未命中明确业务关键词，降级为通用帮助意图");
    }

    private int score(String text, List<String> keywords) {
        int score = 0;
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase(Locale.ROOT))) {
                score++;
            }
        }
        return score;
    }

    private double confidence(int score) {
        return Math.min(0.96, 0.62 + score * 0.08);
    }
}
