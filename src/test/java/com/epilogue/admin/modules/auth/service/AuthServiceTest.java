package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.modules.auth.service.impl.AuthServiceImpl;

import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.security.LoginAttemptService;
import com.epilogue.admin.common.security.TokenService;
import com.epilogue.admin.modules.auth.dto.LoginRequest;
import com.epilogue.admin.modules.auth.dto.UserProfileResponse;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 认证服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private TokenService tokenService;

    @Mock
    private LoginAttemptService loginAttemptService;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.initSynchronization();
        }
    }

    @Test
    @DisplayName("登录成功 - 返回 token 和用户信息")
    void login_success() {
        // given
        LoginRequest request = new LoginRequest("admin", "admin123");
        String clientIp = "127.0.0.1";
        User user = createTestUser();

        when(loginAttemptService.isLocked(clientIp)).thenReturn(false);
        when(authenticationService.authenticate("admin", "admin123")).thenReturn(Optional.of(user));
        when(tokenService.createTokenFromUser(user)).thenReturn("test-token");
        doNothing().when(loginAttemptService).clearAttempts(clientIp);

        // when
        AuthService.LoginResult result = authService.login(request, clientIp);

        // then
        assertNotNull(result);
        assertEquals("test-token", result.token());
        assertNotNull(result.userInfo());
        assertEquals("admin", result.userInfo().getUsername());
        verify(loginAttemptService).clearAttempts(clientIp);
    }

    @Test
    @DisplayName("登录失败 - IP 被锁定")
    void login_ipLocked() {
        // given
        LoginRequest request = new LoginRequest("admin", "admin123");
        String clientIp = "127.0.0.1";

        when(loginAttemptService.isLocked(clientIp)).thenReturn(true);

        // when & then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> authService.login(request, clientIp));
        assertEquals(Messages.LOGIN_LOCKED, exception.getMessage());
    }

    @Test
    @DisplayName("登录失败 - 用户名或密码错误")
    void login_badCredentials() {
        // given
        LoginRequest request = new LoginRequest("admin", "wrong-password");
        String clientIp = "127.0.0.1";

        when(loginAttemptService.isLocked(clientIp)).thenReturn(false);
        when(authenticationService.authenticate("admin", "wrong-password")).thenReturn(Optional.empty());
        doNothing().when(loginAttemptService).recordFailure(clientIp);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> authService.login(request, clientIp));
        assertEquals(Messages.BAD_CREDENTIALS, exception.getMessage());
        verify(loginAttemptService).recordFailure(clientIp);
    }

    @Test
    @DisplayName("登出成功")
    void logout_success() {
        // given
        String authHeader = "Bearer test-token";
        when(tokenService.extractToken(authHeader)).thenReturn("test-token");
        doNothing().when(tokenService).removeToken("test-token");

        // when
        authService.logout(authHeader);

        // then
        verify(tokenService).removeToken("test-token");
    }

    @Test
    @DisplayName("获取当前用户信息 - 成功")
    void getCurrentUser_success() {
        // given
        Long userId = 1L;
        User user = createTestUser();
        when(userMapper.selectById(userId)).thenReturn(user);

        // when
        UserProfileResponse result = authService.getCurrentUser(userId);

        // then
        assertNotNull(result);
        assertEquals("admin", result.getUsername());
        assertEquals("管理员", result.getNickname());
    }

    @Test
    @DisplayName("获取当前用户信息 - 用户不存在")
    void getCurrentUser_notFound() {
        // given
        Long userId = 999L;
        when(userMapper.selectById(userId)).thenReturn(null);

        // when & then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> authService.getCurrentUser(userId));
        assertEquals(Messages.USER_NOT_FOUND, exception.getMessage());
    }

    @Test
    @DisplayName("验证 Token - 成功")
    void validateToken_success() {
        // given
        String token = "valid-token";
        User user = createTestUser();
        when(tokenService.validateToken(token)).thenReturn(Optional.of(user));

        // when
        Optional<User> result = authService.validateToken(token);

        // then
        assertTrue(result.isPresent());
        assertEquals("admin", result.get().getUsername());
    }

    @Test
    @DisplayName("刷新 Token - 成功")
    void refreshToken_success() {
        // given
        String token = "valid-token";
        doNothing().when(tokenService).refreshToken(token);

        // when
        authService.refreshToken(token);

        // then
        verify(tokenService).refreshToken(token);
    }

    private User createTestUser() {
        User user = User.create("admin", "encoded-password", "管理员");
        user.setId(1L);
        user.setEmail("admin@example.com");
        user.setPhone("13800138000");
        user.setRole("系统管理员");
        return user;
    }
}
