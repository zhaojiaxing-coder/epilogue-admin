package com.epilogue.admin.security.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.epilogue.admin.modules.auth.model.User;

/**
 * 认证用户上下文，基于 TransmittableThreadLocal 存储当前请求的登录用户信息。
 * 由 AuthenticationInterceptor 在请求进入时设置，请求结束时清除。
 * 支持跨线程池传递，确保异步任务中能获取当前登录用户。
 *
 * @author epilogue
 */
public class AuthenticationContextHolder {

    private static final TransmittableThreadLocal<User> CONTEXT = new TransmittableThreadLocal<>();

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
        return user != null && user.getId() != null ? user.getId() : null;
    }

    public static void clearContext() {
        CONTEXT.remove();
    }
}
