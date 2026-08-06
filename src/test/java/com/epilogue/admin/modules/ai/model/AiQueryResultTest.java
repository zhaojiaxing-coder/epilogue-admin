package com.epilogue.admin.modules.ai.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AI 查询结果模型测试。
 */
class AiQueryResultTest {

    @Test
    @DisplayName("of 工厂方法填充基础字段")
    void ofFactory() {
        AiQueryResult r = AiQueryResult.of("问题", "SELECT 1", List.of(Map.of("a", 1)),
                List.of("a"), "TABLE", "LLM", 123L);
        assertEquals("问题", r.getQuestion());
        assertEquals("SELECT 1", r.getGeneratedSql());
        assertEquals("TABLE", r.getChartType());
        assertEquals("LLM", r.getCacheLevel());
        assertEquals(123L, r.getExecutionTimeMs());
        assertEquals(1, r.getRows().size());
    }

    @Test
    @DisplayName("applyInsight 填充摘要/洞察/建议/置信度")
    void applyInsight() {
        AiQueryResult r = new AiQueryResult();
        r.applyInsight("摘要", List.of("洞察1"), List.of("建议1"), 0.8);
        assertEquals("摘要", r.getSummary());
        assertEquals(1, r.getInsights().size());
        assertEquals(1, r.getSuggestions().size());
        assertEquals(0.8, r.getConfidence());
    }

    @Test
    @DisplayName("applyClarification 标记澄清态")
    void applyClarification() {
        AiQueryResult r = new AiQueryResult();
        r.applyClarification("你想查哪个指标？", List.of("选项A", "选项B"));
        assertTrue(r.isRequiresClarification());
        assertEquals("你想查哪个指标？", r.getClarificationQuestion());
        assertEquals(2, r.getClarificationOptions().size());
    }

    @Test
    @DisplayName("applyToolCalls 传 null 归一化为空列表")
    void applyToolCallsNull() {
        AiQueryResult r = new AiQueryResult();
        r.applyToolCalls(null);
        assertNotNull(r.getToolCalls());
        assertTrue(r.getToolCalls().isEmpty());
    }

    @Test
    @DisplayName("applyClarification 传 null 选项归一化为空列表")
    void applyClarificationNullOptions() {
        AiQueryResult r = new AiQueryResult();
        r.applyClarification("q", null);
        assertNotNull(r.getClarificationOptions());
        assertTrue(r.getClarificationOptions().isEmpty());
    }
}
