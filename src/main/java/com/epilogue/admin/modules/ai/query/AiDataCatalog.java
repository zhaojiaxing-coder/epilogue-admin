package com.epilogue.admin.modules.ai.query;

import java.util.Set;

/**
 * AI 数据目录：统一维护 NL2SQL 可见业务表、字段说明与安全白名单。
 * <p>先用代码内目录解决业务覆盖面，后续可平滑迁移到数据库配置化目录。</p>
 *
 * @author epilogue
 */
public final class AiDataCatalog {

    private static final Set<String> QUERYABLE_TABLES = Set.of(
            "table_data",
            "sys_user",
            "sys_menu",
            "sys_operation_log",
            "sys_file",
            "sys_dict_type",
            "sys_dict_data",
            "sys_config",
            "sys_notification",
            "ai_query_history",
            "ai_file_analysis_history",
            "ai_metric_event"
    );

    /**
     * 全局敏感字段黑名单，避免 LLM 即使知道表名也读出凭证类字段或他人内容。
     * <p>config_value 可能存放密钥；ocr_text/description 是用户上传文档的正文与模型描述，
     * 不应通过跨用户的 NL2SQL 聚合查询读取。</p>
     */
    private static final Set<String> FORBIDDEN_COLUMNS = Set.of(
            "password",
            "detail_json",
            "config_value",
            "ocr_text",
            "description"
    );

    private AiDataCatalog() {}

    public static Set<String> queryableTables() {
        return QUERYABLE_TABLES;
    }

    public static Set<String> forbiddenColumns() {
        return FORBIDDEN_COLUMNS;
    }

    public static String schemaContext() {
        return """
            你可以查询以下业务表。只能生成只读 SELECT SQL；不要查询未列出的表；不要使用 SELECT *；不要查询敏感字段 password、detail_json、config_value、ocr_text、description。

            === table_data（业务数据表 / 项目经营数据）===
            列：id(BIGINT, 主键), name(VARCHAR, 项目名称), category(VARCHAR, 分类：科技/教育/金融/医疗),
                amount(DECIMAL, 金额), status(VARCHAR, 状态：已完成/进行中/待审核),
                date(DATE, 业务日期), create_time(DATETIME), update_time(DATETIME), del_flag(CHAR, 删除标记)
            常见问题：按分类统计金额、按状态统计项目数、按日期趋势分析金额。
            示例：项目 Alpha, 科技, 12500.00, 已完成, 2024-01-15

            === sys_user（系统用户表 / 用户画像；禁止查询 password 字段）===
            列：id(BIGINT, 主键), username(VARCHAR, 用户名), nickname(VARCHAR, 昵称),
                email(VARCHAR, 邮箱), phone(VARCHAR, 手机号), avatar(VARCHAR, 头像URL),
                status(CHAR, 状态：0=正常/1=停用), role(VARCHAR, 角色),
                create_time(DATETIME), update_time(DATETIME), del_flag(CHAR, 删除标记)
            常见问题：用户数统计、按角色分布、停用用户列表、近期新增用户。

            === sys_menu（系统菜单表 / 功能入口配置）===
            列：id(BIGINT, 主键), parent_id(BIGINT, 父菜单ID), title(VARCHAR, 菜单名称),
                path(VARCHAR, 路由路径), component(VARCHAR, 前端组件路径), icon(VARCHAR, 图标),
                sort(INT, 排序), hidden(TINYINT, 是否隐藏：0显示/1隐藏), status(CHAR, 状态：0正常/1停用),
                create_time(DATETIME), update_time(DATETIME)
            常见问题：菜单数量、停用菜单、隐藏菜单、菜单排序。

            === sys_operation_log（操作日志表 / 审计日志）===
            列：id(BIGINT, 主键), title(VARCHAR, 模块标题), business_type(VARCHAR, 业务类型),
                method(VARCHAR, 方法名), request_method(VARCHAR, 请求方式：GET/POST/PUT/DELETE),
                request_uri(VARCHAR, 请求URI), operator_name(VARCHAR, 操作人), operator_ip(VARCHAR, 操作IP),
                params(TEXT, 请求参数), result(TEXT, 返回结果), status(CHAR, 状态：0成功/1失败),
                error_msg(TEXT, 错误信息), cost_time(BIGINT, 耗时毫秒), create_time(DATETIME)
            常见问题：失败操作排行、接口耗时排行、操作人活跃度、按业务类型统计。

            === sys_file（文件管理表 / 上传文件）===
            列：id(BIGINT, 主键), original_name(VARCHAR, 原始文件名), file_name(VARCHAR, 存储文件名),
                file_path(VARCHAR, 相对路径), file_url(VARCHAR, 访问URL), extension(VARCHAR, 扩展名),
                content_type(VARCHAR, MIME类型), file_size(BIGINT, 文件大小字节), uploader(VARCHAR, 上传人),
                create_time(DATETIME), update_time(DATETIME), del_flag(CHAR, 删除标记)
            常见问题：文件类型分布、上传人排行、文件大小排行、近期上传文件。

            === sys_dict_type（字典类型表）===
            列：id(BIGINT, 主键), dict_name(VARCHAR, 字典名称), dict_type(VARCHAR, 字典类型),
                status(CHAR, 状态：0正常/1停用), remark(VARCHAR, 备注), create_time(DATETIME), update_time(DATETIME)
            常见问题：字典类型数量、停用字典类型、按创建时间查看字典类型。

            === sys_dict_data（字典数据表）===
            列：id(BIGINT, 主键), dict_type(VARCHAR, 字典类型), label(VARCHAR, 字典标签),
                value(VARCHAR, 字典键值), sort(INT, 排序), status(CHAR, 状态：0正常/1停用),
                remark(VARCHAR, 备注), create_time(DATETIME), update_time(DATETIME)
            常见问题：某个字典类型有哪些选项、停用字典项、字典项数量统计。

            === sys_config（参数配置表；避免查询疑似密钥配置值）===
            列：id(BIGINT, 主键), config_name(VARCHAR, 参数名称), config_key(VARCHAR, 参数键名),
                config_value(VARCHAR, 参数键值), config_type(CHAR, 是否系统内置：Y是/N否),
                remark(VARCHAR, 备注), create_time(DATETIME), update_time(DATETIME)
            常见问题：系统参数列表、系统内置参数、自定义参数数量。

            === sys_notification（通知表）===
            列：id(BIGINT, 主键), title(VARCHAR, 通知标题), content(TEXT, 通知内容),
                type(VARCHAR, 通知类型), target_role(VARCHAR, 目标角色), target_user(BIGINT, 目标用户ID),
                is_read(TINYINT, 是否已读：0未读/1已读), read_time(DATETIME), create_time(DATETIME)
            常见问题：未读通知数量、按通知类型统计、某角色通知列表。

            === ai_query_history（AI 查询历史表 / NL2SQL 执行审计）===
            列：id(BIGINT, 主键), user_id(BIGINT, 用户ID), query_text(VARCHAR, 自然语言问题),
                generated_sql(TEXT, 生成SQL), chart_type(VARCHAR, 图表类型), cache_level(VARCHAR, 缓存层级),
                intent_type(VARCHAR, 意图类型), summary(TEXT, AI摘要), confidence(DECIMAL, 置信度),
                row_count(INT, 结果行数), duration_ms(BIGINT, 耗时毫秒), status(VARCHAR, SUCCESS/FAILURE),
                error_message(TEXT, 失败原因), create_time(DATETIME)
            常见问题：AI 查询成功率、平均耗时、失败问题排行、缓存命中分布。

            === ai_file_analysis_history（AI 文件分析历史表）===
            列：id(BIGINT, 主键), user_id(BIGINT, 用户ID), file_name(VARCHAR, 文件名),
                file_type(VARCHAR, MIME类型), file_size(BIGINT, 文件大小), file_hash(VARCHAR, SHA-256摘要),
                ocr_text(MEDIUMTEXT, OCR文本，禁止查询), description(MEDIUMTEXT, 内容描述，禁止查询), summary(TEXT, 摘要),
                duration_ms(BIGINT, 耗时毫秒), status(VARCHAR, SUCCESS/FAILURE), error_message(TEXT, 失败原因),
                create_time(DATETIME)
            常见问题：文件分析成功率、文件类型分布、失败原因、重复文件分析。

            === ai_metric_event（AI 指标事件表 / 可观测性事件）===
            列：id(BIGINT, 主键), user_id(BIGINT, 用户ID), event_type(VARCHAR, 事件类型),
                event_name(VARCHAR, 事件名称), operator(VARCHAR, 工具或执行者), status(VARCHAR, SUCCESS/FAILURE),
                level(VARCHAR, 缓存层级或事件等级), latency_ms(BIGINT, 耗时毫秒), create_time(DATETIME)
            禁止查询 detail_json 明细字段，只能做事件数量、成功率、平均耗时、缓存命中、工具调用、失败分布等聚合分析。
            常见问题：AI 调用成功率、各工具平均耗时、SQL 修复次数、缓存命中分布、近 7 天失败趋势。
            """;
    }
}
