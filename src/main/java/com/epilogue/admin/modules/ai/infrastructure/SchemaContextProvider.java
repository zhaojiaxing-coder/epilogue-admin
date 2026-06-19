package com.epilogue.admin.modules.ai.infrastructure;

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
        return AiDataCatalog.schemaContext();
    }
}
