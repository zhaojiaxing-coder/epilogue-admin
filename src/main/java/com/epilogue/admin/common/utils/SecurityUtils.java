package com.epilogue.admin.common.utils;

import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.security.context.AuthenticationContextHolder;

/**
 * 安全工具类，用于获取当前登录用户信息
 *
 * @author epilogue
 */
public class SecurityUtils {

    /**
     * 获取当前登录用户
     */
    public static SysUser getLoginUser() {
        return AuthenticationContextHolder.getContext();
    }

    /**
     * 获取当前用户 ID
     */
    public static Long getUserId() {
        SysUser user = getLoginUser();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户名
     */
    public static String getUsername() {
        SysUser user = getLoginUser();
        return user != null ? user.getUsername() : null;
    }
}
