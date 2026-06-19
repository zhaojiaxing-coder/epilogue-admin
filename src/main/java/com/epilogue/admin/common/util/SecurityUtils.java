package com.epilogue.admin.common.util;

import com.epilogue.admin.common.foundation.RoleConstants;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.common.security.AuthenticationContextHolder;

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
        return user != null && user.getId() != null ? user.getId() : null;
    }

    public static String getUsername() {
        User user = getLoginUser();
        return user != null ? user.getUsername() : null;
    }

    public static boolean isAdmin() {
        User user = getLoginUser();
        return user != null && (RoleConstants.SYSTEM_ADMIN.equals(user.getRole())
                || RoleConstants.SUPER_ADMIN.equals(user.getRole()));
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new ServiceException(ErrorCode.FORBIDDEN);
        }
    }
}
