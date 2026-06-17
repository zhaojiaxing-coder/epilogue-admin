package com.epilogue.admin.context.ai.infrastructure;

import org.springframework.stereotype.Component;

/**
 * 提供 NL2SQL 所需的数据库表结构上下文（DDL + 字段说明 + 示例数据）
 *
 * @author epilogue
 */
@Component
public class SchemaContextProvider {

    /**
     * 获取所有支持表的 DDL 和说明，作为 LLM 的 system prompt 上下文
     */
    public String getSchemaContext() {
        return """
            === table_data（业务数据表）===
            列：id(BIGINT, 主键), name(VARCHAR, 名称), category(VARCHAR, 分类：科技/教育/金融/医疗),
                amount(DECIMAL, 金额), status(VARCHAR, 状态：已完成/进行中/待审核),
                date(DATE, 日期), create_time(DATETIME), update_time(DATETIME)
            示例：项目 Alpha, 科技, 12500.00, 已完成, 2024-01-15

            === sys_user（系统用户表）===
            列：id(BIGINT, 主键), username(VARCHAR, 用户名), nickname(VARCHAR, 昵称),
                email(VARCHAR, 邮箱), phone(VARCHAR, 手机号), avatar(VARCHAR, 头像URL),
                status(CHAR, 状态：0=正常/1=停用), role(VARCHAR, 角色),
                create_time(DATETIME), update_time(DATETIME)

            === sys_operation_log（操作日志表）===
            列：id(BIGINT, 主键), title(VARCHAR, 模块标题), business_type(VARCHAR, 业务类型),
                method(VARCHAR, 方法名), request_method(VARCHAR, 请求方式：GET/POST/PUT/DELETE),
                request_uri(VARCHAR, 请求URI), operator_name(VARCHAR, 操作人),
                operator_ip(VARCHAR, 操作IP), params(TEXT, 请求参数),
                result(TEXT, 返回结果), status(CHAR, 状态：0=成功/1=失败),
                error_msg(TEXT, 错误信息), cost_time(BIGINT, 耗时毫秒), create_time(DATETIME)

            === sys_file（文件管理表）===
            列：id(BIGINT, 主键), original_name(VARCHAR, 原始文件名), file_name(VARCHAR, 存储文件名),
                file_path(VARCHAR, 相对路径), file_url(VARCHAR, 访问URL),
                extension(VARCHAR, 扩展名), content_type(VARCHAR, MIME类型),
                file_size(BIGINT, 文件大小字节), uploader(VARCHAR, 上传人),
                create_time(DATETIME), update_time(DATETIME)
            """;
    }
}
