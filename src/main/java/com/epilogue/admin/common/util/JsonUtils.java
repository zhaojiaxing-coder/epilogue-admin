package com.epilogue.admin.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

/**
 * JSON 工具类。
 * <p>封装 Jackson ObjectMapper 的常用操作，提供编译时类型安全的序列化/反序列化方法。</p>
 *
 * @author epilogue
 */
@Slf4j
public final class JsonUtils {

    private JsonUtils() {}

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** 获取内部 ObjectMapper 实例（用于需要自定义配置的场景） */
    public static ObjectMapper getMapper() {
        return OBJECT_MAPPER;
    }

    /** 将对象序列化为 JSON 字符串 */
    public static String toJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("JSON 序列化失败: {}", e.getMessage());
            return obj.toString();
        }
    }

    /** 将对象序列化为格式化的 JSON 字符串 */
    public static String toPrettyJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("JSON 格式化序列化失败: {}", e.getMessage());
            return obj.toString();
        }
    }

    /** 将 JSON 字符串反序列化为对象 */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.warn("JSON 反序列化失败: {}", e.getMessage());
            return null;
        }
    }

    /** 将 JSON 字符串反序列化为对象（支持泛型） */
    public static <T> T fromJson(String json, TypeReference<T> typeRef) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            log.warn("JSON 反序列化失败: {}", e.getMessage());
            return null;
        }
    }

}
