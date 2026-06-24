package com.epilogue.admin.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 日期时间工具类。
 * <p>封装常用日期格式化、路径生成等操作，避免业务代码中直接调用 {@link LocalDateTime#now()}。</p>
 *
 * @author epilogue
 */
public final class DateUtils {

    private DateUtils() {}

    /** 标准日期时间格式 */
    public static final String PATTERN_DATETIME = "yyyy-MM-dd HH:mm:ss";
    /** 标准日期格式 */
    public static final String PATTERN_DATE = "yyyy-MM-dd";
    /** 文件路径日期格式：yyyy/MM/dd */
    public static final String PATTERN_PATH = "yyyy/MM/dd";

    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATETIME);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_DATE);
    private static final DateTimeFormatter PATH_FORMATTER = DateTimeFormatter.ofPattern(PATTERN_PATH);

    /** 获取当前日期时间 */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    /** 获取当前日期 */
    public static LocalDate today() {
        return LocalDate.now();
    }

    /** 格式化日期时间为字符串 */
    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATETIME_FORMATTER);
    }

    /** 格式化为指定模式 */
    public static String format(LocalDateTime dateTime, String pattern) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /** 格式化日期为字符串 */
    public static String formatDate(LocalDate date) {
        return date == null ? null : date.format(DATE_FORMATTER);
    }

    /** 生成文件上传日期路径（yyyy/MM/dd） */
    public static String pathDate() {
        return LocalDate.now().format(PATH_FORMATTER);
    }

    /** 解析日期时间字符串 */
    public static LocalDateTime parse(String text) {
        return text == null || text.isBlank() ? null : LocalDateTime.parse(text, DATETIME_FORMATTER);
    }

}
