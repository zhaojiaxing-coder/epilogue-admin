package com.epilogue.admin.modules.system.model;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * 菜单状态枚举
 * <p>库表 status 是 CHAR(1)（0 正常 / 1 停用），必须用 {@link EnumValue} 指定落库值；
 * 否则 MyBatis-Plus 默认按枚举名（"ACTIVE"）写入，严格模式下直接报 1406 Data too long。</p>
 *
 * @author epilogue
 */
public enum MenuStatus {
    ACTIVE("0"), DISABLED("1");

    @EnumValue
    private final String code;
    MenuStatus(String code) { this.code = code; }
    public String getCode() { return code; }
    public static MenuStatus fromCode(String code) {
        for (MenuStatus s : values()) if (s.code.equals(code)) return s;
        throw new IllegalArgumentException("未知菜单状态: " + code);
    }
}
