package com.epilogue.admin.common.foundation;

/**
 * 全局常量
 *
 * @author epilogue
 */
public final class Constants {

    private Constants() {}

    // Token 前缀
    public static final String TOKEN_PREFIX = "Bearer ";

    // 请求头
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";

    // 请求参数名
    public static final String PARAM_TOKEN = "token";

    // Redis Key 前缀
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";
    public static final String LOGIN_FAIL_KEY = "login_fail:";
    /** 用户 -> 其名下全部登录令牌的集合，改密/重置密码时据此批量踢下线。 */
    public static final String USER_TOKENS_KEY = "login_user_tokens:";

    // RabbitMQ
    public static final String LOGIN_EVENT_EXCHANGE = "auth.user.logged_in";
    public static final String LOGIN_EVENT_QUEUE = "auth.user.logged_in";

    // Token 过期时间（分钟），默认 30 分钟
    public static final long TOKEN_EXPIRE_MINUTES = 30;

    // 文件上传基础路径
    public static final String UPLOAD_PATH = "upload";

    // 文件资源访问前缀
    public static final String RESOURCE_PREFIX = "/profile";

    // 默认密码
    public static final String DEFAULT_PASSWORD = "123456";

    // 匿名用户标识
    public static final String ANONYMOUS_USER = "anonymous";

    // 日志截断长度
    public static final int LOG_TRUNCATE_LENGTH = 4000;

    // 数据大屏最近日志条数
    public static final int RECENT_LOG_LIMIT = 10;

    // 通用状态码
    public static final String STATUS_NORMAL = "0";
}
