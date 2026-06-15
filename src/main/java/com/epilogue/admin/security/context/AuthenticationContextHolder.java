package com.epilogue.admin.security.context;

import com.epilogue.admin.entity.SysUser;

/**
 * 认证用户上下文，基于 ThreadLocal 存储当前请求的登录用户信息。
 * 由 AuthenticationInterceptor 在请求进入时设置，请求结束时清除。
 *
 * @author epilogue
 */
public class AuthenticationContextHolder {

    private static final ThreadLocal<SysUser> CONTEXT = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setContext(SysUser user) {
        CONTEXT.set(user);
    }

    /**
     * 获取当前用户
     */
    public static SysUser getContext() {
        return CONTEXT.get();
    }

    /**
     * 清除当前用户（防止内存泄漏）
     */
    public static void clearContext() {
        CONTEXT.remove();
    }
}
