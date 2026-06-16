package com.epilogue.admin.context.system.domain.model;

/**
 * 菜单状态枚举
 *
 * @author epilogue
 */
public enum MenuStatus {
    ACTIVE("0"), DISABLED("1");
    private final String code;
    MenuStatus(String code) { this.code = code; }
    public String getCode() { return code; }
    public static MenuStatus fromCode(String code) {
        for (MenuStatus s : values()) if (s.code.equals(code)) return s;
        throw new IllegalArgumentException("未知菜单状态: " + code);
    }
}
