package com.epilogue.admin.common.constant;

/**
 * 业务类型枚举 — 替代 @OperationLog 注解中的裸字符串
 *
 * @author epilogue
 */
public enum BusinessType {
    LOGIN,
    LOGOUT,
    QUERY,
    CREATE,
    UPDATE,
    DELETE,
    UPLOAD,
    CLEAN,
    OTHER
}
