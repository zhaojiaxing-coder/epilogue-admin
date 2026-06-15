package com.epilogue.admin.common.constant;

/**
 * 全局常量
 *
 * @author epilogue
 */
public class Constants {

    /** Token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** 请求头 Authorization */
    public static final String HEADER_AUTHORIZATION = "Authorization";

    /** 登录 Token 缓存 key 前缀 */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /** Token 过期时间（分钟），默认 30 分钟 */
    public static final long TOKEN_EXPIRE_MINUTES = 30;

    /** 文件上传基础路径 */
    public static final String UPLOAD_PATH = "upload";

    /** 文件资源访问前缀 */
    public static final String RESOURCE_PREFIX = "/profile";
}
