package com.epilogue.admin.common.utils;

import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.security.context.AuthenticationContextHolder;

/**
 * 安全工具类，用于获取当前登录用户信息
 *
 * @author epilogue
 */
public class SecurityUtils {

    public static User getLoginUser() {
        return AuthenticationContextHolder.getContext();
    }

    public static Long getUserId() {
        User user = getLoginUser();
        return user != null && user.getId() != null ? user.getId().toLong() : null;
    }

    public static String getUsername() {
        User user = getLoginUser();
        return user != null ? user.getUsername() : null;
    }
}
