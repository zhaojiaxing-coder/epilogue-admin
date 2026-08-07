package com.epilogue.admin.common.foundation;

/**
 * 提示消息常量 — 统一管理所有中文提示消息
 *
 * @author epilogue
 */
public final class Messages {

    private Messages() {}

    // ---- 通用 ----
    public static final String CREATE_SUCCESS = "新增成功";
    public static final String UPDATE_SUCCESS = "修改成功";
    public static final String DELETE_SUCCESS = "删除成功";
    public static final String CLEAR_SUCCESS = "清空成功";

    // ---- 用户 ----
    public static final String USER_NOT_FOUND = "用户不存在";
    public static final String USERNAME_EXISTS = "用户名已存在";
    public static final String FORGOT_VERIFY_FAILED = "用户名与预留信息不匹配，无法重置密码";
    public static final String REGISTER_SUCCESS = "注册成功";
    public static final String PASSWORD_RESET_SUCCESS = "密码重置成功，请使用新密码登录";
    public static final String CANNOT_DELETE_SELF = "不能删除当前登录用户";
    public static final String WRONG_OLD_PASSWORD = "原密码错误";
    public static final String PASSWORD_REQUIRED = "密码不能为空";
    public static final String PASSWORD_RESET = "密码已重置为 123456";
    public static final String PASSWORD_CHANGED = "密码修改成功";
    public static final String ENABLED = "已启用";
    public static final String DISABLED = "已停用";

    // ---- 认证 ----
    public static final String LOGIN_SUCCESS = "登录成功";
    public static final String LOGOUT_SUCCESS = "登出成功";
    public static final String BAD_CREDENTIALS = "用户名或密码错误";
    public static final String LOGIN_LOCKED = "登录失败次数过多，请15分钟后再试";
    public static final String UNAUTHORIZED = "未登录或 Token 已过期";
    public static final String TOKEN_INVALID = "Token 无效或已过期";

    // ---- 文件 ----
    public static final String FILE_EMPTY = "上传文件不能为空";
    public static final String FILE_OP_FAILED = "文件操作失败，请稍后重试";
    public static final String UNSUPPORTED_FILE_TYPE = "不支持的文件类型: ";
    public static final String UNSUPPORTED_FORMAT = "不支持的文件格式: ";
    public static final String ILLEGAL_PATH = "非法的文件路径";

    // ---- 参数校验 ----
    public static final String VALIDATION_FAILED = "参数校验失败";
    public static final String MISSING_PARAM = "缺少必要参数";
    public static final String TYPE_MISMATCH = "参数类型错误";
    public static final String PARAM_INVALID = "参数不合法";

    // ---- 数据 ----
    public static final String RECORD_NOT_FOUND = "记录不存在";

    // ---- AI ----
    public static final String AI_SERVICE_ERROR = "AI 服务返回异常，请稍后重试";
    public static final String AI_UNAVAILABLE = "AI 查询服务暂时不可用，请稍后重试";
    public static final String AI_FILE_UNAVAILABLE = "AI 文件分析服务暂时不可用，请稍后重试";
}
