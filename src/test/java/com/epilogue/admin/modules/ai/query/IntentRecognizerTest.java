package com.epilogue.admin.modules.ai.query;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 意图识别器测试。覆盖各意图分支、优先级、置信度边界与空输入降级。
 */
class IntentRecognizerTest {

    private final IntentRecognizer recognizer = new IntentRecognizer();

    @Test
    @DisplayName("空输入降级为通用帮助意图")
    void blankFallback() {
        IntentResult r = recognizer.recognize("");
        assertEquals(IntentType.GENERAL_HELP.name(), r.getIntentType());
    }

    @Test
    @DisplayName("日志关键词命中日志分析意图")
    void logAnalysis() {
        IntentResult r = recognizer.recognize("查看最近失败的接口异常日志");
        assertEquals(IntentType.LOG_ANALYSIS.name(), r.getIntentType());
    }

    @Test
    @DisplayName("文件关键词命中文件分析意图")
    void fileAnalysis() {
        IntentResult r = recognizer.recognize("上传文件并解析图片附件");
        assertEquals(IntentType.FILE_ANALYSIS.name(), r.getIntentType());
    }

    @Test
    @DisplayName("图表关键词且数据词少命中图表生成意图")
    void chartGeneration() {
        IntentResult r = recognizer.recognize("生成柱状图和折线图趋势可视化");
        assertEquals(IntentType.CHART_GENERATION.name(), r.getIntentType());
    }

    @Test
    @DisplayName("统计查询关键词命中数据查询意图")
    void dataQuery() {
        IntentResult r = recognizer.recognize("统计各分类的订单数量");
        assertEquals(IntentType.DATA_QUERY.name(), r.getIntentType());
    }

    @Test
    @DisplayName("无业务关键词降级为通用帮助")
    void generalHelpFallback() {
        IntentResult r = recognizer.recognize("你好呀今天天气不错");
        assertEquals(IntentType.GENERAL_HELP.name(), r.getIntentType());
    }

    @Test
    @DisplayName("置信度恒在 [0,1] 区间")
    void confidenceBounded() {
        double c = recognizer.recognize("统计各分类各地区各渠道的订单数量金额分布排行").getConfidence();
        assertTrue(c >= 0.0 && c <= 1.0);
    }
}
