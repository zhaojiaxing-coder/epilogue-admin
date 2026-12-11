package com.epilogue.admin.modules.ai.query;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlSafetyValidatorTest {

    private SqlSafetyValidator validator;

    @BeforeEach
    void setUp() {
        validator = new SqlSafetyValidator();
        ReflectionTestUtils.setField(validator, "maxResults", 200);
    }

    @Test
    @DisplayName("正常 SELECT 通过并自动补充 LIMIT")
    void allowSelectAndAppendLimit() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id, username from sys_user where status = 1"
        );

        assertTrue(result.valid());
        assertTrue(result.normalizedSql().toUpperCase().contains("LIMIT 200"));
    }

    @Test
    @DisplayName("已有 LIMIT 超过上限时压缩到最大值")
    void clampOversizedLimit() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id from sys_operation_log limit 9999"
        );

        assertTrue(result.valid());
        assertTrue(result.normalizedSql().toUpperCase().contains("LIMIT 200"));
    }

    @Test
    @DisplayName("已有合法 LIMIT 时保留原值")
    void keepSafeLimit() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id from sys_file limit 20"
        );

        assertTrue(result.valid());
        assertTrue(result.normalizedSql().toUpperCase().contains("LIMIT 20"));
    }

    @Test
    @DisplayName("扩展后的业务表白名单允许菜单、字典、配置、通知、AI 历史和指标事件查询")
    void allowExpandedBusinessTables() {
        assertTrue(validator.validateAndNormalize("select id, title from sys_menu where status = '0'").valid());
        assertTrue(validator.validateAndNormalize("select id, dict_name from sys_dict_type").valid());
        assertTrue(validator.validateAndNormalize("select id, label from sys_dict_data where dict_type = 'sys_status'").valid());
        assertTrue(validator.validateAndNormalize("select id, config_name from sys_config").valid());
        assertTrue(validator.validateAndNormalize("select id, title from sys_notification where is_read = 0").valid());
        assertTrue(validator.validateAndNormalize("select id, query_text, status from ai_query_history").valid());
        assertTrue(validator.validateAndNormalize("select id, file_name, status from ai_file_analysis_history").valid());
        assertTrue(validator.validateAndNormalize("select event_type, count(id) as event_count from ai_metric_event group by event_type").valid());
    }

    @Test
    @DisplayName("拒绝 SELECT 星号查询，避免扩大字段暴露面")
    void rejectSelectAll() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize("select * from sys_user");

        assertFalse(result.valid());
        assertTrue(result.reason().contains("SELECT *"));
    }

    @Test
    @DisplayName("拒绝查询敏感字段 password")
    void rejectSensitiveColumn() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize("select id, username, password from sys_user");

        assertFalse(result.valid());
        assertTrue(result.reason().contains("敏感字段"));
    }

    @Test
    @DisplayName("拒绝查询指标事件明细 detail_json")
    void rejectMetricDetailJson() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id, detail_json from ai_metric_event"
        );

        assertFalse(result.valid());
        assertTrue(result.reason().contains("敏感字段"));
    }

    @Test
    @DisplayName("拒绝查询系统配置值与用户文档正文")
    void rejectConfigValueAndDocumentText() {
        assertTrue(validator.validateAndNormalize("select id, config_value from sys_config")
                .reason().contains("敏感字段"));
        assertTrue(validator.validateAndNormalize("select id, ocr_text from ai_file_analysis_history")
                .reason().contains("敏感字段"));
        assertTrue(validator.validateAndNormalize("select id, description from ai_file_analysis_history")
                .reason().contains("敏感字段"));
    }

    @Test
    @DisplayName("拒绝持有行锁的查询")
    void rejectLockingSelect() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id from sys_user for update"
        );

        assertFalse(result.valid());
        assertTrue(result.reason().contains("行锁"));
    }

    @Test
    @DisplayName("拒绝多语句和分号拼接")
    void rejectMultiStatements() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id from sys_user; drop table sys_user"
        );

        assertFalse(result.valid());
        assertEquals("禁止多语句或分号拼接", result.reason());
    }

    @Test
    @DisplayName("拒绝非 SELECT 语句")
    void rejectDmlAndDdl() {
        assertFalse(validator.validateAndNormalize("delete from sys_user where id = 1").valid());
        assertFalse(validator.validateAndNormalize("update sys_user set username = 'x'").valid());
        assertFalse(validator.validateAndNormalize("drop table sys_user").valid());
    }

    @Test
    @DisplayName("拒绝访问系统库")
    void rejectSystemSchema() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select table_name from information_schema.tables"
        );

        assertFalse(result.valid());
        assertTrue(result.reason().contains("系统库"));
    }

    @Test
    @DisplayName("拒绝访问非白名单业务表")
    void rejectNonWhitelistedTable() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select id from secret_table"
        );

        assertFalse(result.valid());
        assertTrue(result.reason().contains("未授权表"));
    }

    @Test
    @DisplayName("拒绝危险函数")
    void rejectDangerousFunction() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select sleep(1) from sys_user"
        );

        assertFalse(result.valid());
        assertTrue(result.reason().contains("危险函数"));
    }

    @Test
    @DisplayName("字符串字面量中的危险词不影响校验")
    void ignoreDangerousWordsInStringLiteral() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select 'drop table sys_user' as message from sys_user limit 5"
        );

        assertTrue(result.valid());
    }

    @Test
    @DisplayName("解析失败直接拒绝")
    void rejectInvalidSql() {
        SqlSafetyValidator.ValidationResult result = validator.validateAndNormalize(
                "select from where"
        );

        assertFalse(result.valid());
        assertTrue(result.reason().contains("解析失败") || result.reason().contains("校验失败"));
    }
}
