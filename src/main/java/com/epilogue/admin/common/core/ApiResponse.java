package com.epilogue.admin.common.core;

import com.epilogue.admin.common.context.RequestContext;
import com.epilogue.admin.common.enums.HttpStatus;
import com.epilogue.admin.common.exception.ErrorCode;

import java.time.LocalDateTime;

/**
 * 统一响应结果封装，所有 Controller 方法均返回此对象。
 * <p>使用泛型 POJO 替代 HashMap，提供编译时类型安全。</p>
 *
 * <p>响应格式: { "code": 200, "message": "success", "data": {...},
 * "traceId": "...", "timestamp": "...", "path": "/api/...", "details": null }</p>
 *
 * @param <T> data 字段的类型
 * @author epilogue
 */
public class ApiResponse<T> {

    private static final long serialVersionUID = 1L;

    private final int code;
    private final String message;
    private final T data;
    private final String traceId;
    private final String timestamp;
    private final String path;
    private final Object details;

    private ApiResponse(int code, String message, T data, Object details) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = RequestContext.getTraceId();
        this.timestamp = LocalDateTime.now().toString();
        this.path = RequestContext.getPath();
        this.details = details;
    }

    // ---------- 静态工厂方法 ----------

    /** 操作成功（无数据） */
    public static ApiResponse<Void> success() {
        return new ApiResponse<>(HttpStatus.SUCCESS, "success", null, null);
    }

    /** 操作成功（带数据） */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(HttpStatus.SUCCESS, "success", data, null);
    }

    /** 操作成功（自定义消息 + 数据） */
    public static <T> ApiResponse<T> success(String msg, T data) {
        return new ApiResponse<>(HttpStatus.SUCCESS, msg, data, null);
    }

    /** 操作失败（默认消息） */
    public static ApiResponse<Void> error() {
        return new ApiResponse<>(ErrorCode.SYSTEM_ERROR.getCode(), ErrorCode.SYSTEM_ERROR.getMessage(), null, null);
    }

    /** 操作失败（自定义消息） */
    public static ApiResponse<Void> error(String msg) {
        return new ApiResponse<>(ErrorCode.BUSINESS_ERROR.getCode(), msg, null, null);
    }

    /** 操作失败（自定义状态码 + 消息） */
    public static ApiResponse<Void> error(int code, String msg) {
        return new ApiResponse<>(code, msg, null, null);
    }

    /** 操作失败（错误码枚举） */
    public static ApiResponse<Void> error(ErrorCode errorCode) {
        return new ApiResponse<>(errorCode.getCode(), errorCode.getMessage(), null, null);
    }

    /** 操作失败（错误码枚举 + 自定义消息） */
    public static ApiResponse<Void> error(ErrorCode errorCode, String msg) {
        return new ApiResponse<>(errorCode.getCode(), msg, null, null);
    }

    /** 操作失败（错误码枚举 + 自定义消息 + 错误详情） */
    public static ApiResponse<Void> error(ErrorCode errorCode, String msg, Object details) {
        return new ApiResponse<>(errorCode.getCode(), msg, null, details);
    }

    /** 操作失败（自定义状态码 + 消息 + 错误详情） */
    public static ApiResponse<Void> error(int code, String msg, Object details) {
        return new ApiResponse<>(code, msg, null, details);
    }

    // ---------- 便捷方法 ----------

    public boolean isSuccess() {
        return code == HttpStatus.SUCCESS;
    }

    // ---------- Getters ----------

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public String getTraceId() {
        return traceId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getPath() {
        return path;
    }

    public Object getDetails() {
        return details;
    }
}
