package com.epilogue.admin.modules.ai.infrastructure.sse;

import com.epilogue.admin.modules.ai.infrastructure.sse.AiQueryTaskRegistry.QueryTask;
import com.epilogue.admin.modules.ai.infrastructure.sse.AiQueryTaskRegistry.TaskStatus;
import com.epilogue.admin.modules.auth.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiQueryTaskRegistryTest {

    private AiQueryTaskRegistry registry;
    private User user;

    @BeforeEach
    void setUp() {
        registry = new AiQueryTaskRegistry();
        ReflectionTestUtils.setField(registry, "taskTtlSeconds", 300L);
        user = new User();
        user.setId(1001L);
        user.setUsername("tester");
    }

    @Test
    @DisplayName("创建任务后可启动一次并绑定用户")
    void createAndStartTaskOnce() {
        QueryTask task = registry.create("统计用户数", user);

        Optional<QueryTask> started = registry.start(task.taskId());

        assertTrue(started.isPresent());
        assertEquals(TaskStatus.RUNNING, started.get().status());
        assertEquals(user.getId(), started.get().user().getId());
        assertFalse(registry.start(task.taskId()).isPresent());
    }

    @Test
    @DisplayName("过期任务不可启动")
    void expiredTaskCannotStart() {
        ReflectionTestUtils.setField(registry, "taskTtlSeconds", -1L);
        QueryTask task = registry.create("统计用户数", user);

        assertFalse(registry.start(task.taskId()).isPresent());
    }

    @Test
    @DisplayName("创建任务必须绑定登录用户")
    void createRequiresUser() {
        assertThrows(IllegalStateException.class, () -> registry.create("统计用户数", null));
    }
}
