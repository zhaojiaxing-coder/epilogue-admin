package com.epilogue.admin.modules.ai.controller;

import com.epilogue.admin.common.log.OperationLog;
import com.epilogue.admin.common.log.BusinessType;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.ai.constant.AiSseConstants;
import com.epilogue.admin.modules.ai.dto.AiQueryTaskResponse;
import com.epilogue.admin.modules.ai.dto.Nl2SqlRequest;
import com.epilogue.admin.modules.ai.dto.Nl2SqlResponse;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.runtime.AiQueryTaskRegistry;
import com.epilogue.admin.modules.ai.runtime.AiQueryTaskRegistry.QueryTask;
import com.epilogue.admin.modules.ai.runtime.RateLimiter;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.service.AiQueryService;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.common.security.AuthenticationContextHolder;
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
    private final RateLimiter rateLimiter;
    private final Executor taskExecutor;

    public AiQueryController(AiQueryService aiQueryService,
                             AiMetricsService metricsService,
                             AiQueryTaskRegistry taskRegistry,
                             RateLimiter rateLimiter,
                             @Qualifier("taskExecutor") Executor taskExecutor) {
        this.aiQueryService = aiQueryService;
        this.metricsService = metricsService;
        this.taskRegistry = taskRegistry;
        this.rateLimiter = rateLimiter;
        this.taskExecutor = taskExecutor;
    }

    @Operation(summary = "自然语言查询", description = "输入自然语言问题，AI 自动生成 SQL 并返回查询结果")
    @OperationLog(title = "AI 智能查询", businessType = BusinessType.QUERY)
    @PostMapping("/query")
    public ApiResponse query(@Valid @RequestBody Nl2SqlRequest request) {
        try {
            checkQueryRateLimit();
            AiQueryResult result = aiQueryService.query(request.getQuestion());
            return ApiResponse.success(toResponse(result));
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    @Operation(summary = "创建 AI 查询流式任务", description = "通过正常鉴权创建短期 taskId，避免 EventSource URL 暴露登录 token")
    @PostMapping("/query-tasks")
    public ApiResponse<AiQueryTaskResponse> createQueryTask(@Valid @RequestBody Nl2SqlRequest request) {
        try {
            checkQueryRateLimit();
            QueryTask task = taskRegistry.create(request.getQuestion(), SecurityUtils.getLoginUser());
            long expiresInSeconds = Math.max(0, Duration.between(Instant.now(), task.expiresAt()).toSeconds());
            return ApiResponse.success(new AiQueryTaskResponse(task.taskId(), expiresInSeconds));
        } catch (IllegalStateException e) {
            throw new ServiceException(ErrorCode.AI_RATE_LIMITED, e.getMessage());
        }
    }

    @Operation(summary = "查询 AI 查询任务状态", description = "用于前端轮询短期 SSE 任务状态和失败原因")
    @GetMapping("/query-tasks/{taskId}")
    public ApiResponse<Map<String, Object>> getQueryTask(@PathVariable String taskId) {
        QueryTask task = taskRegistry.get(taskId)
                .orElseThrow(() -> new ServiceException(ErrorCode.NOT_FOUND, "AI 查询任务不存在或已过期"));
        Long userId = SecurityUtils.getUserId();
        if (userId == null || task.user() == null || !userId.equals(task.user().getId())) {
            throw new ServiceException(ErrorCode.FORBIDDEN);
        }
        return ApiResponse.success(Map.of(
                AiSseConstants.FIELD_TASK_ID, task.taskId(),
                AiSseConstants.FIELD_STATUS, task.status().name(),
                AiSseConstants.FIELD_CREATED_AT, task.createdAt().toString(),
                AiSseConstants.FIELD_EXPIRES_AT, task.expiresAt().toString(),
                AiSseConstants.FIELD_EXPIRED, task.isExpired(),
                AiSseConstants.FIELD_ERROR_MESSAGE, task.errorMessage() == null ? "" : task.errorMessage()
        ));
    }

    @Operation(summary = "订阅 AI 查询任务流", description = "通过短期 taskId 订阅 SSE 进度和最终结果")
    @GetMapping(value = "/query-tasks/{taskId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter queryTaskStream(@PathVariable String taskId, HttpServletResponse response) {
        configureSseResponse(response);
        SseEmitter emitter = new SseEmitter(AiSseConstants.DEFAULT_TIMEOUT_MS);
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
        configureSseResponse(response);
        SseEmitter emitter = new SseEmitter(AiSseConstants.DEFAULT_TIMEOUT_MS);
        emitter.onTimeout(() -> metricsService.recordSseDisconnect("连接超时"));
        emitter.onError(error -> metricsService.recordSseDisconnect(error.getMessage()));
        try {
            checkQueryRateLimit();
            taskExecutor.execute(() -> runQueryStream(question, emitter));
        } catch (Exception e) {
            taskExecutor.execute(() -> sendImmediateFailureEvent(AiSseConstants.STAGE_ERROR, e.getMessage(), emitter));
        }
        return emitter;
    }

    private void configureSseResponse(HttpServletResponse response) {
        response.setHeader(AiSseConstants.HEADER_CACHE_CONTROL, AiSseConstants.CACHE_CONTROL_NO_CACHE);
        response.setHeader(AiSseConstants.HEADER_X_ACCEL_BUFFERING, AiSseConstants.DISABLE_ACCEL_BUFFERING);
    }

    private void checkQueryRateLimit() {
        Long userId = SecurityUtils.getUserId();
        if (userId != null && !rateLimiter.tryAcquireQuery(userId.toString())) {
            throw new ServiceException(ErrorCode.AI_RATE_LIMITED);
        }
    }

    private void runQueryStream(String question, SseEmitter emitter) {
        try {
            sendEvent(emitter, AiSseConstants.EVENT_CONNECTED, Map.of(AiSseConstants.FIELD_MESSAGE, "AI 查询流已连接", AiSseConstants.FIELD_PROGRESS, 0));
            AiQueryResult result = aiQueryService.query(question, (stage, message, progress, payload) ->
                    sendEvent(emitter, AiSseConstants.EVENT_PROGRESS, Map.of(
                            AiSseConstants.FIELD_STAGE, stage,
                            AiSseConstants.FIELD_MESSAGE, message,
                            AiSseConstants.FIELD_PROGRESS, progress == null ? 0 : progress,
                            AiSseConstants.FIELD_PAYLOAD, payload == null ? Map.of() : payload
                    ))
            );
            sendEvent(emitter, AiSseConstants.EVENT_DONE, Map.of(
                    AiSseConstants.FIELD_STAGE, AiSseConstants.STAGE_DONE,
                    AiSseConstants.FIELD_MESSAGE, "查询完成",
                    AiSseConstants.FIELD_PROGRESS, 100,
                    AiSseConstants.FIELD_RESULT, toResponse(result)
            ));
            emitter.complete();
        } catch (Exception e) {
            log.warn("AI 查询流式接口失败: {}", e.getMessage(), e);
            metricsService.recordAiFailure(e.getMessage());
            try {
                sendEvent(emitter, AiSseConstants.EVENT_FAILED, Map.of(
                        AiSseConstants.FIELD_STAGE, AiSseConstants.STAGE_ERROR,
                        AiSseConstants.FIELD_MESSAGE, e.getMessage() == null ? "AI 查询失败" : e.getMessage(),
                        AiSseConstants.FIELD_PROGRESS, 0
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
            sendEvent(emitter, AiSseConstants.EVENT_CONNECTED, Map.of(AiSseConstants.FIELD_MESSAGE, "AI 查询任务流已连接", AiSseConstants.FIELD_PROGRESS, 0, AiSseConstants.FIELD_TASK_ID, task.taskId()));
            AiQueryResult result = aiQueryService.query(task.question(), (stage, message, progress, payload) ->
                    sendEvent(emitter, AiSseConstants.EVENT_PROGRESS, Map.of(
                            AiSseConstants.FIELD_STAGE, stage,
                            AiSseConstants.FIELD_MESSAGE, message,
                            AiSseConstants.FIELD_PROGRESS, progress == null ? 0 : progress,
                            AiSseConstants.FIELD_PAYLOAD, payload == null ? Map.of() : payload
                    ))
            );
            sendEvent(emitter, AiSseConstants.EVENT_DONE, Map.of(
                    AiSseConstants.FIELD_STAGE, AiSseConstants.STAGE_DONE,
                    AiSseConstants.FIELD_MESSAGE, "查询完成",
                    AiSseConstants.FIELD_PROGRESS, 100,
                    AiSseConstants.FIELD_TASK_ID, task.taskId(),
                    AiSseConstants.FIELD_RESULT, toResponse(result)
            ));
            taskRegistry.complete(task.taskId());
            emitter.complete();
        } catch (Exception e) {
            log.warn("AI 查询任务流式接口失败: taskId={}, userId={}, message={}",
                    task.taskId(), user == null ? null : user.getId(), e.getMessage(), e);
            taskRegistry.fail(task.taskId(), e.getMessage());
            metricsService.recordAiFailure(e.getMessage());
            try {
                sendEvent(emitter, AiSseConstants.EVENT_FAILED, Map.of(
                        AiSseConstants.FIELD_STAGE, AiSseConstants.STAGE_ERROR,
                        AiSseConstants.FIELD_MESSAGE, e.getMessage() == null ? "AI 查询失败" : e.getMessage(),
                        AiSseConstants.FIELD_PROGRESS, 0,
                        AiSseConstants.FIELD_TASK_ID, task.taskId()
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
            sendEvent(emitter, AiSseConstants.EVENT_FAILED, Map.of(
                    AiSseConstants.FIELD_STAGE, AiSseConstants.STAGE_ERROR,
                    AiSseConstants.FIELD_MESSAGE, "AI 查询任务不存在、已过期或已被订阅",
                    AiSseConstants.FIELD_PROGRESS, 0,
                    AiSseConstants.FIELD_TASK_ID, taskId
            ));
        } finally {
            emitter.complete();
        }
    }

    private void sendImmediateFailureEvent(String stage, String message, SseEmitter emitter) {
        try {
            sendEvent(emitter, AiSseConstants.EVENT_FAILED, Map.of(
                    AiSseConstants.FIELD_STAGE, stage,
                    AiSseConstants.FIELD_MESSAGE, message == null || message.isBlank() ? "AI 查询失败" : message,
                    AiSseConstants.FIELD_PROGRESS, 0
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
                .requiresClarification(result.isRequiresClarification())
                .clarificationQuestion(result.getClarificationQuestion())
                .clarificationOptions(result.getClarificationOptions())
                .build();
    }
}
