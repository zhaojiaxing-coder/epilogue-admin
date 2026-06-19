package com.epilogue.admin.modules.ai.controller;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.core.ApiResponse;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.modules.ai.dto.AiQueryTaskResponse;
import com.epilogue.admin.modules.ai.dto.Nl2SqlRequest;
import com.epilogue.admin.modules.ai.dto.Nl2SqlResponse;
import com.epilogue.admin.modules.ai.infrastructure.metrics.AiMetricsService;
import com.epilogue.admin.modules.ai.infrastructure.sse.AiQueryTaskRegistry;
import com.epilogue.admin.modules.ai.infrastructure.sse.AiQueryTaskRegistry.QueryTask;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.service.AiQueryService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.security.context.AuthenticationContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;

/**
 * AI 自然语言查询控制器
 *
 * @author epilogue
 */
@Tag(name = "AI 智能查询", description = "NL2SQL 自然语言转 SQL 查询接口")
@RestController
@RequestMapping("/api/ai")
@Validated
public class AiQueryController {

    private static final Logger log = LoggerFactory.getLogger(AiQueryController.class);

    private final AiQueryService aiQueryService;
    private final AiMetricsService metricsService;
    private final AiQueryTaskRegistry taskRegistry;
    private final Executor taskExecutor;

    public AiQueryController(AiQueryService aiQueryService,
                             AiMetricsService metricsService,
                             AiQueryTaskRegistry taskRegistry,
                             @Qualifier("taskExecutor") Executor taskExecutor) {
        this.aiQueryService = aiQueryService;
        this.metricsService = metricsService;
        this.taskRegistry = taskRegistry;
        this.taskExecutor = taskExecutor;
    }

    @Operation(summary = "自然语言查询", description = "输入自然语言问题，AI 自动生成 SQL 并返回查询结果")
    @OperationLog(title = "AI 智能查询", businessType = BusinessType.QUERY)
    @PostMapping("/query")
    public ApiResponse query(@Valid @RequestBody Nl2SqlRequest request) {
        try {
            AiQueryResult result = aiQueryService.query(request.getQuestion());
            return ApiResponse.success(toResponse(result));
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    @Operation(summary = "创建 AI 查询流式任务", description = "通过正常鉴权创建短期 taskId，避免 EventSource URL 暴露登录 token")
    @PostMapping("/query-tasks")
    public ApiResponse<AiQueryTaskResponse> createQueryTask(@Valid @RequestBody Nl2SqlRequest request) {
        QueryTask task = taskRegistry.create(request.getQuestion(), SecurityUtils.getLoginUser());
        long expiresInSeconds = Math.max(0, Duration.between(Instant.now(), task.expiresAt()).toSeconds());
        return ApiResponse.success(new AiQueryTaskResponse(task.taskId(), expiresInSeconds));
    }

    @Operation(summary = "订阅 AI 查询任务流", description = "通过短期 taskId 订阅 SSE 进度和最终结果")
    @GetMapping(value = "/query-tasks/{taskId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter queryTaskStream(@PathVariable String taskId, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("X-Accel-Buffering", "no");
        SseEmitter emitter = new SseEmitter(120_000L);
        emitter.onTimeout(() -> {
            taskRegistry.fail(taskId, "连接超时");
            metricsService.recordSseDisconnect("连接超时");
        });
        emitter.onError(error -> {
            taskRegistry.fail(taskId, error.getMessage());
            metricsService.recordSseDisconnect(error.getMessage());
        });

        Optional<QueryTask> taskOpt = taskRegistry.start(taskId);
        if (taskOpt.isEmpty()) {
            taskExecutor.execute(() -> sendRejectedTaskEvent(taskId, emitter));
            return emitter;
        }

        taskExecutor.execute(() -> runQueryTaskStream(taskOpt.get(), emitter));
        return emitter;
    }

    @Operation(summary = "自然语言查询（SSE 流式进度）", description = "通过 SSE 返回 AI 查询执行阶段，完成后发送最终查询结果")
    @GetMapping(value = "/query-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter queryStream(@RequestParam @NotBlank String question, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("X-Accel-Buffering", "no");
        SseEmitter emitter = new SseEmitter(120_000L);
        emitter.onTimeout(() -> metricsService.recordSseDisconnect("连接超时"));
        emitter.onError(error -> metricsService.recordSseDisconnect(error.getMessage()));
        taskExecutor.execute(() -> runQueryStream(question, emitter));
        return emitter;
    }

    private void runQueryStream(String question, SseEmitter emitter) {
        try {
            sendEvent(emitter, "connected", Map.of("message", "AI 查询流已连接", "progress", 0));
            AiQueryResult result = aiQueryService.query(question, (stage, message, progress, payload) ->
                    sendEvent(emitter, "progress", Map.of(
                            "stage", stage,
                            "message", message,
                            "progress", progress == null ? 0 : progress,
                            "payload", payload == null ? Map.of() : payload
                    ))
            );
            sendEvent(emitter, "done", Map.of(
                    "stage", "DONE",
                    "message", "查询完成",
                    "progress", 100,
                    "result", toResponse(result)
            ));
            emitter.complete();
        } catch (Exception e) {
            log.warn("AI 查询流式接口失败: {}", e.getMessage(), e);
            metricsService.recordAiFailure(e.getMessage());
            try {
                sendEvent(emitter, "failed", Map.of(
                        "stage", "ERROR",
                        "message", e.getMessage() == null ? "AI 查询失败" : e.getMessage(),
                        "progress", 0
                ));
            } finally {
                emitter.complete();
            }
        }
    }

    private void runQueryTaskStream(QueryTask task, SseEmitter emitter) {
        User user = task.user();
        try {
            AuthenticationContextHolder.setContext(user);
            sendEvent(emitter, "connected", Map.of("message", "AI 查询任务流已连接", "progress", 0, "taskId", task.taskId()));
            AiQueryResult result = aiQueryService.query(task.question(), (stage, message, progress, payload) ->
                    sendEvent(emitter, "progress", Map.of(
                            "stage", stage,
                            "message", message,
                            "progress", progress == null ? 0 : progress,
                            "payload", payload == null ? Map.of() : payload
                    ))
            );
            sendEvent(emitter, "done", Map.of(
                    "stage", "DONE",
                    "message", "查询完成",
                    "progress", 100,
                    "taskId", task.taskId(),
                    "result", toResponse(result)
            ));
            taskRegistry.complete(task.taskId());
            emitter.complete();
        } catch (Exception e) {
            log.warn("AI 查询任务流式接口失败: taskId={}, userId={}, message={}",
                    task.taskId(), user == null ? null : user.getId(), e.getMessage(), e);
            taskRegistry.fail(task.taskId(), e.getMessage());
            metricsService.recordAiFailure(e.getMessage());
            try {
                sendEvent(emitter, "failed", Map.of(
                        "stage", "ERROR",
                        "message", e.getMessage() == null ? "AI 查询失败" : e.getMessage(),
                        "progress", 0,
                        "taskId", task.taskId()
                ));
            } finally {
                emitter.complete();
            }
        } finally {
            AuthenticationContextHolder.clearContext();
        }
    }

    private void sendRejectedTaskEvent(String taskId, SseEmitter emitter) {
        try {
            sendEvent(emitter, "failed", Map.of(
                    "stage", "ERROR",
                    "message", "AI 查询任务不存在、已过期或已被订阅",
                    "progress", 0,
                    "taskId", taskId
            ));
        } finally {
            emitter.complete();
        }
    }

    private void sendEvent(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException e) {
            metricsService.recordSseDisconnect(e.getMessage());
            throw new IllegalStateException("SSE 事件发送失败", e);
        }
    }

    private Nl2SqlResponse toResponse(AiQueryResult result) {
        return Nl2SqlResponse.builder()
                .question(result.getQuestion())
                .generatedSql(result.getGeneratedSql())
                .rows(result.getRows())
                .columns(result.getColumns())
                .chartType(result.getChartType())
                .cacheLevel(result.getCacheLevel())
                .executionTimeMs(result.getExecutionTimeMs())
                .summary(result.getSummary())
                .insights(result.getInsights())
                .suggestions(result.getSuggestions())
                .confidence(result.getConfidence())
                .intent(result.getIntent())
                .agentPlan(result.getAgentPlan())
                .toolCalls(result.getToolCalls())
                .build();
    }
}
