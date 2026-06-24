package com.epilogue.admin.modules.ai.query;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchemaContextProviderTest {

    @Test
    @DisplayName("Schema 上下文覆盖主要业务表并提示敏感字段约束")
    void schemaContextCoversBusinessTables() {
        String context = new SchemaContextProvider().getSchemaContext();

        assertTrue(context.contains("table_data"));
        assertTrue(context.contains("sys_user"));
        assertTrue(context.contains("sys_menu"));
        assertTrue(context.contains("sys_dict_type"));
        assertTrue(context.contains("sys_dict_data"));
        assertTrue(context.contains("sys_config"));
        assertTrue(context.contains("sys_notification"));
        assertTrue(context.contains("ai_query_history"));
        assertTrue(context.contains("ai_file_analysis_history"));
        assertTrue(context.contains("ai_metric_event"));
        assertTrue(context.contains("不要使用 SELECT *"));
        assertTrue(context.contains("不要查询敏感字段 password、detail_json"));
        assertTrue(context.contains("禁止查询 detail_json 明细字段"));
        assertFalse(context.contains("secret_table"));
    }
}
