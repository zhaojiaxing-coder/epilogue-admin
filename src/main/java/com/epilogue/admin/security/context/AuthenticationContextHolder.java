package com.epilogue.admin.security.context;

import com.epilogue.admin.context.auth.domain.model.User;

/**
 * 认证用户上下文，基于 ThreadLocal 存储当前请求的登录用户信息。
 * 由 AuthenticationInterceptor 在请求进入时设置，请求结束时清除。
 *
 * @author epilogue
 */
public class AuthenticationContextHolder {

    private static final ThreadLocal<User> CONTEXT = new ThreadLocal<>();

    public static void setContext(User user) {
        CONTEXT.set(user);
    }

    public static User getContext() {
        return CONTEXT.get();
    }

    public static String getCurrentUsername() {
        User user = CONTEXT.get();
        return user != null ? user.getUsername() : null;
    }

    public static Long getCurrentUserId() {
        User user = CONTEXT.get();
        return user != null && user.getId() != null ? user.getId().toLong() : null;
    }

    public static void clearContext() {
        CONTEXT.remove();
    }
}
