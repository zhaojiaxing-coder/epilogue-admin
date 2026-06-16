package com.epilogue.admin.context.auth.domain.service;

import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.model.UserId;
import com.epilogue.admin.context.auth.domain.model.UserStatus;
import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * 领域服务单元测试 — 仅需 Mockito，无需 Spring 容器
 *
 * <p>AuthenticationService 依赖 UserRepository 接口（而非具体实现），
 * 测试时 Mock 该接口即可，无需启动数据库或 Spring 上下文。</p>
 *
 * @author epilogue
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationService 领域服务")
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService(userRepository);
    }

    @Nested
    @DisplayName("authenticate")
    class Authenticate {

        @Test
        @DisplayName("正确密码应认证成功")
        void shouldAuthenticateWithCorrectPassword() {
            User user = User.create("admin", authenticationService.encodePassword("admin123"), "管理员");
            user.setId(UserId.of(1L));
            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

            Optional<User> result = authenticationService.authenticate("admin", "admin123");

            assertTrue(result.isPresent());
            assertEquals("admin", result.get().getUsername());
        }

        @Test
        @DisplayName("错误密码应返回空")
        void shouldReturnEmptyForWrongPassword() {
            User user = User.create("admin", authenticationService.encodePassword("admin123"), "管理员");
            when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

            Optional<User> result = authenticationService.authenticate("admin", "wrong");

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("不存在的用户应返回空")
        void shouldReturnEmptyForUnknownUser() {
            when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

            Optional<User> result = authenticationService.authenticate("ghost", "any");

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("已停用用户应返回空")
        void shouldReturnEmptyForDisabledUser() {
            User user = User.create("disabled", authenticationService.encodePassword("pwd"), "已停用");
            user.disable();
            when(userRepository.findByUsername("disabled")).thenReturn(Optional.of(user));

            Optional<User> result = authenticationService.authenticate("disabled", "pwd");

            assertTrue(result.isEmpty());
        }
    }
}
