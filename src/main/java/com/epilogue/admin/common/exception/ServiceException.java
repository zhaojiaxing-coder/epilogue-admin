package com.epilogue.admin.common.exception;

/**
 * 业务异常，由 Service 层抛出，GlobalExceptionHandler 统一捕获处理
 *
 * @author epilogue
 */
public class ServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 错误码 */
    private int code;

    /** 错误消息 */
    private String message;

    public ServiceException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public ServiceException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
