package com.epilogue.admin.context.auth.domain.model;

import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import com.epilogue.admin.shared.domain.DomainEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 领域模型单元测试 — 无需 Spring 容器，纯 POJO 测试
 *
 * <p>对比传统 Service 测试（需启动 Spring + Mock Mapper），
 * 领域模型测试零依赖、毫秒级执行，体现 DDD 的可测试性优势。</p>
 *
 * @author epilogue
 */
@DisplayName("User 聚合根领域行为")
class UserTest {

    @Nested
    @DisplayName("工厂方法 create")
    class Create {

        @Test
        @DisplayName("应创建状态为 ACTIVE 的用户")
        void shouldCreateActiveUser() {
            User user = User.create("zhangsan", "$2a$10$encoded", "张三");

            assertEquals("zhangsan", user.getUsername());
            assertEquals("张三", user.getNickname());
            assertEquals(UserStatus.ACTIVE, user.getStatus());
            assertTrue(user.isActive());
            assertNotNull(user.getCreateTime());
            assertNotNull(user.getUpdateTime());
        }
    }

    @Nested
    @DisplayName("领域行为 changePassword")
    class ChangePassword {

        @Test
        @DisplayName("应更新密码并刷新更新时间")
        void shouldUpdatePasswordAndTimestamp() throws InterruptedException {
            User user = User.create("admin", "$2a$10$old", "管理员");
            Thread.sleep(1); // 确保时间差

            user.changePassword("$2a$10$new");

            assertEquals("$2a$10$new", user.getPassword());
            assertTrue(user.getUpdateTime().isAfter(user.getCreateTime()));
        }
    }

    @Nested
    @DisplayName("领域行为 updateProfile")
    class UpdateProfile {

        @Test
        @DisplayName("应更新所有个人信息字段")
        void shouldUpdateAllProfileFields() {
            User user = User.create("admin", "$2a$10$pwd", "管理员");

            user.updateProfile("新昵称", "new@test.com", "13900001111", "/avatar.png");

            assertEquals("新昵称", user.getNickname());
            assertEquals("new@test.com", user.getEmail());
            assertEquals("13900001111", user.getPhone());
            assertEquals("/avatar.png", user.getAvatar());
        }
    }

    @Nested
    @DisplayName("领域行为 disable / enable")
    class StatusTransition {

        @Test
        @DisplayName("disable 后 isActive 应返回 false")
        void shouldBeInactiveAfterDisable() {
            User user = User.create("admin", "$2a$10$pwd", "管理员");

            user.disable();

            assertEquals(UserStatus.DISABLED, user.getStatus());
            assertFalse(user.isActive());
        }

        @Test
        @DisplayName("enable 后 isActive 应返回 true")
        void shouldBeActiveAfterEnable() {
            User user = User.create("admin", "$2a$10$pwd", "管理员");
            user.disable();

            user.enable();

            assertEquals(UserStatus.ACTIVE, user.getStatus());
            assertTrue(user.isActive());
        }
    }

    @Nested
    @DisplayName("领域事件")
    class DomainEvents {

        @Test
        @DisplayName("registerEvent 后 pullDomainEvents 应返回已注册事件并清空")
        void shouldCollectAndClearEvents() {
            User user = User.create("admin", "$2a$10$pwd", "管理员");
            UserLoggedInEvent event = new UserLoggedInEvent("1", "admin", "127.0.0.1");

            user.registerEvent(event);
            List<DomainEvent> events = user.pullDomainEvents();

            assertEquals(1, events.size());
            assertEquals("auth.user.logged_in", events.get(0).eventType());

            // 第二次 pull 应为空
            assertTrue(user.pullDomainEvents().isEmpty());
        }
    }
}
