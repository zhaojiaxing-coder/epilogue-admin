package com.epilogue.admin.common.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 登录尝试限制服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private LoginAttemptService loginAttemptService;

    private static final String TEST_IP = "192.168.1.1";

    @Test
    @DisplayName("检查 IP 未被锁定")
    void isLocked_notLocked() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);

        assertFalse(loginAttemptService.isLocked(TEST_IP));
    }

    @Test
    @DisplayName("检查 IP 已被锁定")
    void isLocked_locked() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(5);

        assertTrue(loginAttemptService.isLocked(TEST_IP));
    }

    @Test
    @DisplayName("记录登录失败 - 首次")
    void recordFailure_first() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(1L);

        loginAttemptService.recordFailure(TEST_IP);

        verify(valueOperations).increment(anyString());
        verify(redisTemplate).expire(anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("记录登录失败 - 非首次")
    void recordFailure_notFirst() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(2L);

        loginAttemptService.recordFailure(TEST_IP);

        verify(valueOperations).increment(anyString());
        verify(redisTemplate, never()).expire(anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("清除登录尝试记录")
    void clearAttempts() {
        when(redisTemplate.delete(anyString())).thenReturn(true);

        loginAttemptService.clearAttempts(TEST_IP);

        verify(redisTemplate).delete(anyString());
    }
}
