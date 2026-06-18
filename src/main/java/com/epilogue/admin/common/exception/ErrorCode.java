package com.epilogue.admin.common.exception;

import lombok.Getter;

/**
 * 统一错误码定义。
 *
 * <p>错误码按类型分段，便于前端提示、日志检索和后续业务模块复用。</p>
 *
 * @author epilogue
 */
@Getter
public enum ErrorCode {

    SUCCESS(200, "success"),

    PARAM_ERROR(400001, "参数错误"),
    PARAM_VALIDATION_FAILED(400002, "参数校验失败"),
    PARAM_TYPE_MISMATCH(400003, "参数类型错误"),
    REQUEST_BODY_INVALID(400004, "请求体格式错误"),

    UNAUTHORIZED(401001, "未登录或 Token 已过期"),
    FORBIDDEN(403001, "没有权限访问"),
    NOT_FOUND(404001, "资源不存在"),

    BUSINESS_ERROR(500001, "业务处理失败"),
    SYSTEM_ERROR(500000, "服务器内部错误，请联系管理员"),

    // AI 模块错误码 (5001xx 段)
    AI_QUERY_FAILED(500101, "AI 查询失败，请稍后重试"),
    AI_FILE_ANALYSIS_FAILED(500102, "AI 文件分析失败，请稍后重试"),
    AI_RATE_LIMITED(500103, "AI 请求过于频繁，请稍后重试"),
    AI_UNSUPPORTED_FILE(500104, "不支持的文件类型");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    // Explicit getters
    public int getCode() { return code; }
    public String getMessage() { return message; }
}
