package com.epilogue.admin.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 日期工具类单元测试
 */
class DateUtilsTest {

    @Test
    @DisplayName("获取当前日期时间")
    void now() {
        LocalDateTime now = DateUtils.now();
        assertNotNull(now);
    }

    @Test
    @DisplayName("获取当前日期")
    void today() {
        LocalDate today = DateUtils.today();
        assertNotNull(today);
        assertEquals(LocalDate.now(), today);
    }

    @Test
    @DisplayName("格式化日期时间")
    void format() {
        LocalDateTime dt = LocalDateTime.of(2026, 6, 24, 12, 30, 0);
        String result = DateUtils.format(dt);
        assertEquals("2026-06-24 12:30:00", result);
    }

    @Test
    @DisplayName("格式化日期时间 - null")
    void format_null() {
        assertNull(DateUtils.format(null));
    }

    @Test
    @DisplayName("格式化日期")
    void formatDate() {
        LocalDate date = LocalDate.of(2026, 6, 24);
        String result = DateUtils.formatDate(date);
        assertEquals("2026-06-24", result);
    }

    @Test
    @DisplayName("格式化日期 - null")
    void formatDate_null() {
        assertNull(DateUtils.formatDate(null));
    }

    @Test
    @DisplayName("生成文件路径日期")
    void pathDate() {
        String result = DateUtils.pathDate();
        assertNotNull(result);
        assertTrue(result.matches("\\d{4}/\\d{2}/\\d{2}"));
    }

    @Test
    @DisplayName("解析日期时间字符串")
    void parse() {
        LocalDateTime result = DateUtils.parse("2026-06-24 12:30:00");
        assertNotNull(result);
        assertEquals(2026, result.getYear());
        assertEquals(6, result.getMonthValue());
        assertEquals(24, result.getDayOfMonth());
    }

    @Test
    @DisplayName("解析日期时间 - null")
    void parse_null() {
        assertNull(DateUtils.parse(null));
    }

    @Test
    @DisplayName("解析日期时间 - 空白")
    void parse_blank() {
        assertNull(DateUtils.parse("   "));
    }
}
