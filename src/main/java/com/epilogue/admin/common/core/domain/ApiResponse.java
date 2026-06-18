package com.epilogue.admin.common.core.domain;

import com.epilogue.admin.common.context.RequestContext;
import com.epilogue.admin.common.enums.HttpStatus;
import com.epilogue.admin.common.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.HashMap;

/**
 * 统一响应结果封装，所有 Controller 方法均返回此对象。
 *
 * <p>新响应格式: { "code": 200, "message": "success", "data": {...},
 * "traceId": "...", "timestamp": "...", "path": "/api/...", "details": null }</p>
 *
 * @author epilogue
 */
public class ApiResponse extends HashMap<String, Object> {

    private static final long serialVersionUID = 1L;

    // 状态码 key
    public static final String CODE_TAG = "code";

    // 消息 key
    public static final String MESSAGE_TAG = "message";

    // 数据 key
    public static final String DATA_TAG = "data";

    // 链路追踪 key
    public static final String TRACE_ID_TAG = "traceId";

    // 响应时间 key
    public static final String TIMESTAMP_TAG = "timestamp";

    // 请求路径 key
    public static final String PATH_TAG = "path";

    // 错误详情 key
    public static final String DETAILS_TAG = "details";

    /**
     * 构造方法
     *
     * @param code 状态码
     * @param msg  消息
     * @param data 数据
     */
    public ApiResponse(int code, String msg, Object data) {
        this(code, msg, data, null);
    }

    /**
     * 构造方法
     *
     * @param code    状态码
     * @param msg     消息
     * @param data    数据
     * @param details 错误详情
     */
    public ApiResponse(int code, String msg, Object data, Object details) {
        super.put(CODE_TAG, code);
        super.put(MESSAGE_TAG, msg);
        super.put(TRACE_ID_TAG, RequestContext.getTraceId());
        super.put(TIMESTAMP_TAG, LocalDateTime.now().toString());
        super.put(PATH_TAG, RequestContext.getPath());
        if (data != null) {
            super.put(DATA_TAG, data);
        }
        if (details != null) {
            super.put(DETAILS_TAG, details);
        }
    }

    // 操作成功（无数据）
    public static ApiResponse success() {
        return new ApiResponse(HttpStatus.SUCCESS, "success", null);
    }

    // 操作成功（带数据）
    public static ApiResponse success(Object data) {
        return new ApiResponse(HttpStatus.SUCCESS, "success", data);
    }

    // 操作成功（自定义消息 + 数据）
    public static ApiResponse success(String msg, Object data) {
        return new ApiResponse(HttpStatus.SUCCESS, msg, data);
    }

    // 操作失败（默认消息）
    public static ApiResponse error() {
        return new ApiResponse(ErrorCode.SYSTEM_ERROR.getCode(), ErrorCode.SYSTEM_ERROR.getMessage(), null);
    }

    // 操作失败（自定义消息）
    public static ApiResponse error(String msg) {
        return new ApiResponse(ErrorCode.BUSINESS_ERROR.getCode(), msg, null);
    }

    // 操作失败（自定义状态码 + 消息）
    public static ApiResponse error(int code, String msg) {
        return new ApiResponse(code, msg, null);
    }

    // 操作失败（错误码枚举）
    public static ApiResponse error(ErrorCode errorCode) {
        return new ApiResponse(errorCode.getCode(), errorCode.getMessage(), null);
    }

    // 操作失败（错误码枚举 + 自定义消息）
    public static ApiResponse error(ErrorCode errorCode, String msg) {
        return new ApiResponse(errorCode.getCode(), msg, null);
    }

    // 操作失败（错误码枚举 + 自定义消息 + 错误详情）
    public static ApiResponse error(ErrorCode errorCode, String msg, Object details) {
        return new ApiResponse(errorCode.getCode(), msg, null, details);
    }
}
