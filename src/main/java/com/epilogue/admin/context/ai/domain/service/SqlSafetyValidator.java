package com.epilogue.admin.context.ai.domain.service;

import java.util.Set;

/**
 * SQL 安全校验领域服务 — 确保 LLM 生成的 SQL 只读且安全
 *
 * @author epilogue
 */
public class SqlSafetyValidator {

    private static final Set<String> FORBIDDEN_KEYWORDS = Set.of(
        "DROP", "DELETE", "UPDATE", "INSERT", "ALTER", "CREATE",
        "TRUNCATE", "RENAME", "REPLACE", "EXEC", "EXECUTE", "GRANT", "REVOKE"
    );

    /**
     * 校验 SQL 安全性
     * @param sql 待校验的 SQL 语句
     * @return 校验通过返回 true
     */
    public boolean validate(String sql) {
        if (sql == null || sql.isBlank()) {
            return false;
        }
        String upper = sql.toUpperCase().trim();

        // 1. 必须以 SELECT 开头
        if (!upper.startsWith("SELECT")) {
            return false;
        }

        // 2. 禁止危险关键字
        for (String keyword : FORBIDDEN_KEYWORDS) {
            if (upper.contains(keyword)) {
                return false;
            }
        }

        return true;
    }
}
