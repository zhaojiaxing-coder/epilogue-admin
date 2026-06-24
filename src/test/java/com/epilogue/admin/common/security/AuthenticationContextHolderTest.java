package com.epilogue.admin.common.security;

import com.epilogue.admin.modules.auth.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 认证上下文持有者单元测试
 */
class AuthenticationContextHolderTest {

    @BeforeEach
    @AfterEach
    void cleanUp() {
        AuthenticationContextHolder.clearContext();
    }

    @Test
    @DisplayName("设置和获取上下文")
    void setAndGetContext() {
        User user = User.create("admin", "pass", "管理员");
        user.setId(1L);

        AuthenticationContextHolder.setContext(user);

        assertEquals(user, AuthenticationContextHolder.getContext());
        assertEquals("admin", AuthenticationContextHolder.getCurrentUsername());
        assertEquals(1L, AuthenticationContextHolder.getCurrentUserId());
    }

    @Test
    @DisplayName("获取上下文 - 未设置")
    void getContext_notSet() {
        assertNull(AuthenticationContextHolder.getContext());
        assertNull(AuthenticationContextHolder.getCurrentUsername());
        assertNull(AuthenticationContextHolder.getCurrentUserId());
    }

    @Test
    @DisplayName("清除上下文")
    void clearContext() {
        User user = User.create("admin", "pass", "管理员");
        AuthenticationContextHolder.setContext(user);

        AuthenticationContextHolder.clearContext();

        assertNull(AuthenticationContextHolder.getContext());
    }
}
