package com.epilogue.admin.common.exception;

import lombok.Getter;

import java.io.Serial;

/**
 * 业务异常，由 Service 层抛出，GlobalExceptionHandler 统一捕获处理
 *
 * @author epilogue
 */
@Getter
public class ServiceException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    // 错误码
    private int code;

    // 错误消息
    private String message;

    // 错误详情
    private Object details;

    public ServiceException(String message) {
        super(message);
        this.code = ErrorCode.BUSINESS_ERROR.getCode();
        this.message = message;
    }

    public ServiceException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
    }

    public ServiceException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
        this.message = message;
    }

    public ServiceException(ErrorCode errorCode, String message, Object details) {
        super(message);
        this.code = errorCode.getCode();
        this.message = message;
        this.details = details;
    }

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public ServiceException(int code, String message, Object details) {
        super(message);
        this.code = code;
        this.message = message;
        this.details = details;
    }

    // Explicit getters
    public int getCode() { return code; }
    public String getMessage() { return message; }
    public Object getDetails() { return details; }
}
