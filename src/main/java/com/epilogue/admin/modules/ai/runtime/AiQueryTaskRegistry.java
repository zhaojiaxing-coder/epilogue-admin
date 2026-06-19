package com.epilogue.admin.modules.ai.runtime;

import com.epilogue.admin.modules.auth.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI 查询 SSE 任务注册表。
 *
 * <p>POST 创建任务时完成正常鉴权，GET SSE 只携带短期 taskId，避免把登录 token 暴露到 URL。</p>
 *
 * @author epilogue
 */
@Component
public class AiQueryTaskRegistry {

    private final ConcurrentHashMap<String, QueryTask> tasks = new ConcurrentHashMap<>();

    @Value("${ai.sse.task-ttl-seconds:300}")
    private long taskTtlSeconds;

    @Value("${ai.sse.max-active-tasks-per-user:5}")
    private int maxActiveTasksPerUser = 5;

    public QueryTask create(String question, User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalStateException("创建 AI 查询任务需要登录用户");
        }
        if (countActiveTasks(user.getId()) >= maxActiveTasksPerUser) {
            throw new IllegalStateException("当前用户 AI 查询任务过多，请稍后再试");
        }
        String taskId = UUID.randomUUID().toString().replace("-", "");
        Instant now = Instant.now();
        QueryTask task = new QueryTask(
                taskId,
                question,
                user,
                TaskStatus.PENDING,
                now,
                now.plus(Duration.ofSeconds(taskTtlSeconds)),
                null
        );
        tasks.put(taskId, task);
        return task;
    }

    public Optional<QueryTask> start(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            return Optional.empty();
        }
        QueryTask current = tasks.get(taskId);
        if (current == null || current.isExpired() || current.status() != TaskStatus.PENDING) {
            return Optional.empty();
        }
        QueryTask running = current.withStatus(TaskStatus.RUNNING, null);
        return tasks.replace(taskId, current, running) ? Optional.of(running) : Optional.empty();
    }

    public Optional<QueryTask> get(String taskId) {
        QueryTask task = tasks.get(taskId);
        if (task == null || task.isExpired()) {
            return Optional.empty();
        }
        return Optional.of(task);
    }

    public void complete(String taskId) {
        updateStatus(taskId, TaskStatus.SUCCEEDED, null);
    }

    public void fail(String taskId, String reason) {
        updateStatus(taskId, TaskStatus.FAILED, reason);
    }

    private void updateStatus(String taskId, TaskStatus status, String errorMessage) {
        tasks.computeIfPresent(taskId, (id, task) -> task.withStatus(status, errorMessage));
    }

    @Scheduled(fixedDelayString = "${ai.sse.cleanup-interval-ms:60000}")
    public void cleanupExpiredTasks() {
        tasks.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    private long countActiveTasks(Long userId) {
        return tasks.values().stream()
                .filter(task -> !task.isExpired())
                .filter(task -> task.user() != null && userId.equals(task.user().getId()))
                .filter(task -> task.status() == TaskStatus.PENDING || task.status() == TaskStatus.RUNNING)
                .count();
    }

    public enum TaskStatus {
        PENDING,
        RUNNING,
        SUCCEEDED,
        FAILED,
        EXPIRED
    }

    public record QueryTask(
            String taskId,
            String question,
            User user,
            TaskStatus status,
            Instant createdAt,
            Instant expiresAt,
            String errorMessage
    ) {
        public boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }

        public QueryTask withStatus(TaskStatus status, String errorMessage) {
            return new QueryTask(taskId, question, user, status, createdAt, expiresAt, errorMessage);
        }
    }
}
