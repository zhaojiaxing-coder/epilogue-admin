package com.epilogue.admin.common.foundation;

/**
 * 角色常量
 *
 * @author epilogue
 */
public final class RoleConstants {

    private RoleConstants() {}

    public static final String SYSTEM_ADMIN = "系统管理员";
    public static final String NORMAL_USER = "普通用户";

    public static boolean isAdminRole(String role) {
        return SYSTEM_ADMIN.equals(role);
    }
}
