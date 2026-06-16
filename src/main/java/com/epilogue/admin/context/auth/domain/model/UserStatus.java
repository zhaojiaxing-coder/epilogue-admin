package com.epilogue.admin.context.auth.domain.model;

/**
 * 用户状态枚举
 *
 * @author epilogue
 */
public enum UserStatus {
    ACTIVE("0", "正常"),
    DISABLED("1", "停用");

    private final String code;
    private final String desc;

    UserStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() { return code; }
    public String getDesc() { return desc; }

    public static UserStatus fromCode(String code) {
        for (UserStatus status : values()) {
            if (status.code.equals(code)) return status;
        }
        throw new IllegalArgumentException("未知的用户状态: " + code);
    }
}
