package com.epilogue.admin.common.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 登录尝试限制服务单元测试。
 *
 * <p>实现已改用 {@link StringRedisTemplate}（计数值为数字字符串，读写序列化一致），
 * 并在每次 recordFailure 时校验 TTL 存在性以杜绝永久锁定，测试同步更新。</p>
 */
@ExtendWith(MockitoExtension.class)
class LoginAttemptServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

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
        when(valueOperations.get(anyString())).thenReturn("5");

        assertTrue(loginAttemptService.isLocked(TEST_IP));
    }

    @Test
    @DisplayName("非数字计数值不应误判锁定")
    void isLocked_malformedValue() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn("not-a-number");

        assertFalse(loginAttemptService.isLocked(TEST_IP));
    }

    @Test
    @DisplayName("记录登录失败 - 首次应设置 TTL")
    void recordFailure_first() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(1L);
        when(redisTemplate.getExpire(anyString(), any(TimeUnit.class))).thenReturn(-1L);

        loginAttemptService.recordFailure(TEST_IP);

        verify(valueOperations).increment(anyString());
        verify(redisTemplate).expire(anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("记录登录失败 - 非首次且 TTL 正常则不重设")
    void recordFailure_notFirst() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(2L);
        when(redisTemplate.getExpire(anyString(), any(TimeUnit.class))).thenReturn(600L);

        loginAttemptService.recordFailure(TEST_IP);

        verify(valueOperations).increment(anyString());
        verify(redisTemplate, never()).expire(anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("记录登录失败 - 计数存在但无 TTL 时补设，避免永久锁定")
    void recordFailure_missingTtlGetsRepaired() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(3L);
        when(redisTemplate.getExpire(anyString(), any(TimeUnit.class))).thenReturn(-1L);

        loginAttemptService.recordFailure(TEST_IP);

        verify(redisTemplate).expire(anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("清除登录尝试记录")
    void clearAttempts() {
        when(redisTemplate.delete(anyString())).thenReturn(true);

        loginAttemptService.clearAttempts(TEST_IP);

        verify(redisTemplate).delete(anyString());
    }
}
