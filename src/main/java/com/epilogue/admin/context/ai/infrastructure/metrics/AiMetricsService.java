package com.epilogue.admin.context.ai.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * AI 模块可观测性指标服务 — 基于 Micrometer
 *
 * @author epilogue
 */
@Component
public class AiMetricsService {

    private final MeterRegistry registry;

    // LLM 调用指标
    private final Counter llmCallTotal;
    private final Counter llmCallSuccess;
    private final Counter llmCallFailure;
    private final Timer llmCallLatency;

    // 缓存命中指标
    private final Counter cacheHitExact;
    private final Counter cacheHitSemantic;
    private final Counter cacheMiss;

    // Token 消耗指标
    private final Counter tokenConsumed;

    public AiMetricsService(MeterRegistry registry) {
        this.registry = registry;

        this.llmCallTotal = Counter.builder("ai.llm.call.total")
                .description("LLM API 调用总次数")
                .tag("module", "ai")
                .register(registry);

        this.llmCallSuccess = Counter.builder("ai.llm.call.success")
                .description("LLM API 调用成功次数")
                .tag("module", "ai")
                .register(registry);

        this.llmCallFailure = Counter.builder("ai.llm.call.failure")
                .description("LLM API 调用失败次数")
                .tag("module", "ai")
                .register(registry);

        this.llmCallLatency = Timer.builder("ai.llm.call.latency")
                .description("LLM API 调用延迟")
                .tag("module", "ai")
                .register(registry);

        this.cacheHitExact = Counter.builder("ai.cache.hit")
                .description("缓存命中次数")
                .tag("module", "ai")
                .tag("level", "EXACT")
                .register(registry);

        this.cacheHitSemantic = Counter.builder("ai.cache.hit")
                .description("缓存命中次数")
                .tag("module", "ai")
                .tag("level", "SEMANTIC")
                .register(registry);

        this.cacheMiss = Counter.builder("ai.cache.miss")
                .description("缓存未命中次数")
                .tag("module", "ai")
                .register(registry);

        this.tokenConsumed = Counter.builder("ai.token.consumed")
                .description("Token 消耗总量")
                .tag("module", "ai")
                .register(registry);
    }

    // ---- LLM 调用 ----

    public void recordLlmCall(String model, boolean success, long latencyMs) {
        llmCallTotal.increment();
        if (success) {
            llmCallSuccess.increment();
        } else {
            llmCallFailure.increment();
        }
        llmCallLatency.record(latencyMs, TimeUnit.MILLISECONDS);
    }

    // ---- 缓存命中 ----

    public void recordCacheHit(String level) {
        if ("EXACT".equals(level)) {
            cacheHitExact.increment();
        } else {
            cacheHitSemantic.increment();
        }
    }

    public void recordCacheMiss() {
        cacheMiss.increment();
    }

    // ---- Token 消耗 ----

    public void recordTokenConsumed(long tokens) {
        tokenConsumed.increment(tokens);
    }
}
