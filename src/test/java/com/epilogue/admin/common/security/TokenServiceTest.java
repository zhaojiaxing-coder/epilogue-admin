package com.epilogue.admin.common.security;

import com.epilogue.admin.modules.auth.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * TokenService 纯逻辑测试（extractToken 与空值分支，无需真实 Redis）。
 */
class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        RedisTemplate<String, Object> redis = mock(RedisTemplate.class);
        UserMapper userMapper = mock(UserMapper.class);
        tokenService = new TokenService(redis, userMapper);
    }

    @Test
    @DisplayName("从 Bearer 头提取 token")
    void extractBearer() {
        assertEquals("abc123", tokenService.extractToken("Bearer abc123"));
    }

    @Test
    @DisplayName("非 Bearer 头返回 null")
    void extractNonBearer() {
        assertNull(tokenService.extractToken("Basic xxx"));
        assertNull(tokenService.extractToken("abc123"));
        assertNull(tokenService.extractToken(null));
    }

    @Test
    @DisplayName("空/null token 校验返回空且不抛异常")
    void validateBlankToken() {
        assertEquals(Optional.empty(), tokenService.validateToken(null));
        assertEquals(Optional.empty(), tokenService.validateToken(""));
        assertEquals(Optional.empty(), tokenService.validateToken("   "));
    }

    @Test
    @DisplayName("空 token 的 refresh/remove 静默处理，不抛异常")
    void refreshRemoveBlankNoop() {
        assertDoesNotThrow(() -> tokenService.refreshToken(null));
        assertDoesNotThrow(() -> tokenService.refreshToken(""));
        assertDoesNotThrow(() -> tokenService.removeToken(null));
        assertDoesNotThrow(() -> tokenService.removeToken(""));
    }

    @Test
    @DisplayName("为 null 用户创建 token 抛异常")
    void createTokenNullUser() {
        assertThrows(IllegalArgumentException.class, () -> tokenService.createTokenFromUser(null));
    }
}
