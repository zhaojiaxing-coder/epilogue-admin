package com.epilogue.admin.modules.ai.infrastructure.metrics;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiMetricsServiceTest {

    @Test
    @DisplayName("快照同时返回 intentConfidence 与兼容字段 intentAccuracy")
    void snapshotReturnsIntentConfidenceAndCompatibilityField() {
        AiMetricsService service = new AiMetricsService(new SimpleMeterRegistry());

        service.recordIntent("DATA_QUERY", 0.8);
        service.recordIntent("LOG_ANALYSIS", 1.0);

        Map<String, Object> snapshot = service.snapshot();

        assertEquals(90.0, snapshot.get("intentConfidence"));
        assertEquals(90.0, snapshot.get("intentAccuracy"));
        assertTrue(snapshot.containsKey("intentConfidenceTrend"));
        assertTrue(snapshot.containsKey("intentAccuracyTrend"));
    }

    @Test
    @DisplayName("安全、权限、失败与 SSE 指标进入快照")
    void snapshotReturnsFailureAndGuardMetrics() {
        AiMetricsService service = new AiMetricsService(new SimpleMeterRegistry());

        service.recordSqlSafetyBlocked("非白名单表");
        service.recordHistoryAccessDenied(10L);
        service.recordAiFailure("SQL 执行失败");
        service.recordSseDisconnect("客户端断开");
        service.recordLlmCall("deepseek", false, 120L);

        Map<String, Object> snapshot = service.snapshot();

        assertEquals(1L, snapshot.get("sqlSafetyBlocked"));
        assertEquals(1L, snapshot.get("historyAccessDenied"));
        assertEquals(1L, snapshot.get("aiFailures"));
        assertEquals(1L, snapshot.get("sseDisconnect"));
        assertEquals(1L, snapshot.get("llmFailures"));
        assertEquals(4L, snapshot.get("pipelineLogs"));
    }
}
