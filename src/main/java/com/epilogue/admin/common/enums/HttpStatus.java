package com.epilogue.admin.common.enums;

/**
 * 通用 HTTP 状态码常量
 *
 * @author epilogue
 */
public class HttpStatus {

    /** 操作成功 */
    public static final int SUCCESS = 200;

    /** 系统内部错误 */
    public static final int ERROR = 500;

    /** 未授权 */
    public static final int UNAUTHORIZED = 401;

    /** 无权限 */
    public static final int FORBIDDEN = 403;

    /** 资源不存在 */
    public static final int NOT_FOUND = 404;

    /** 参数错误 */
    public static final int BAD_REQUEST = 400;
}
