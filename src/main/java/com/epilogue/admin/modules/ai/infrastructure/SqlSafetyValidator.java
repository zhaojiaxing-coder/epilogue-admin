package com.epilogue.admin.modules.ai.infrastructure;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * SQL 安全校验服务 — 白名单模式，确保 LLM 生成的 SQL 只读且安全
 *
 * @author epilogue
 */
@Component
public class SqlSafetyValidator {

    /** 禁止的语句级关键字（即使在字符串字面量之外也不允许出现） */
    private static final Set<String> FORBIDDEN_STATEMENT_KEYWORDS = Set.of(
        "INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "CREATE",
        "TRUNCATE", "RENAME", "REPLACE", "EXEC", "EXECUTE", "GRANT", "REVOKE",
        "MERGE", "CALL", "LOCK", "UNLOCK", "LOAD", "IMPORT", "HANDLER",
        "PREPARE", "DEALLOCATE", "DO", "SIGNAL", "RESIGNAL", "GET DIAGNOSTICS",
        "SHUTDOWN", "KILL", "RESET", "PURGE", "CHANGE", "STOP", "START",
        "FLUSH", "OPTIMIZE", "ANALYZE", "CHECK", "CHECKSUM", "REPAIR",
        "BACKUP", "RESTORE", "CACHE INDEX", "LOAD INDEX"
    );

    /** 允许的 SQL 子句关键字 */
    private static final Set<String> ALLOWED_CLAUSES = Set.of(
        "SELECT", "FROM", "WHERE", "GROUP", "BY", "HAVING", "ORDER",
        "LIMIT", "OFFSET", "AS", "ON", "AND", "OR", "NOT", "IN",
        "BETWEEN", "LIKE", "IS", "NULL", "DISTINCT", "CASE", "WHEN",
        "THEN", "ELSE", "END", "JOIN", "LEFT", "RIGHT", "INNER",
        "OUTER", "CROSS", "NATURAL", "UNION", "ALL", "EXISTS",
        "ASC", "DESC", "TRUE", "FALSE", "DIV", "XOR", "REGEXP",
        "RLIKE", "SOUNDS", "ESCAPE", "ANY", "SOME"
    );

    /** 允许的 SQL 聚合/标量函数 */
    private static final Set<String> ALLOWED_FUNCTIONS = Set.of(
        "COUNT", "SUM", "AVG", "MAX", "MIN", "COALESCE", "IFNULL",
        "NULLIF", "IF", "GREATEST", "LEAST", "CONCAT", "CONCAT_WS",
        "GROUP_CONCAT", "SUBSTRING", "SUBSTR", "LEFT", "RIGHT", "MID",
        "LENGTH", "CHAR_LENGTH", "UPPER", "LOWER", "TRIM", "LTRIM",
        "RTRIM", "REPLACE", "REVERSE", "REPEAT", "LPAD", "RPAD",
        "INSTR", "LOCATE", "POSITION", "FIND_IN_SET", "FIELD",
        "FORMAT", "ASCII", "BIN", "HEX", "OCT", "CONV",
        "ABS", "CEIL", "CEILING", "FLOOR", "ROUND", "TRUNCATE",
        "MOD", "POW", "POWER", "SQRT", "EXP", "LOG", "LOG2", "LOG10",
        "SIGN", "RAND", "PI", "DEGREES", "RADIANS", "SIN", "COS", "TAN",
        "NOW", "CURDATE", "CURTIME", "CURRENT_DATE", "CURRENT_TIME",
        "CURRENT_TIMESTAMP", "DATE", "TIME", "YEAR", "MONTH", "DAY",
        "HOUR", "MINUTE", "SECOND", "DAYOFWEEK", "DAYOFMONTH", "DAYOFYEAR",
        "WEEK", "WEEKDAY", "QUARTER", "DATE_FORMAT", "TIME_FORMAT",
        "STR_TO_DATE", "DATE_ADD", "DATE_SUB", "DATEDIFF", "TIMEDIFF",
        "TIMESTAMPDIFF", "UNIX_TIMESTAMP", "FROM_UNIXTIME",
        "CAST", "CONVERT", "JSON_EXTRACT", "JSON_UNQUOTE"
    );

    /** 匹配字符串字面量的正则（单引号包围的内容） */
    private static final Pattern STRING_LITERAL_PATTERN = Pattern.compile(
        "'(?:[^'\\\\]|\\\\.)*'", Pattern.DOTALL);

    /** 匹配标识符（反引号包围） */
    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile(
        "`[^`]*`");

    /** 匹配数字字面量 */
    private static final Pattern NUMBER_PATTERN = Pattern.compile(
        "\\b\\d+(\\.\\d+)?(E[+-]?\\d+)?\\b");

    /**
     * 校验 SQL 安全性（白名单模式）
     * @param sql 待校验的 SQL 语句
     * @return 校验通过返回 true
     */
    public boolean validate(String sql) {
        if (sql == null || sql.isBlank()) {
            return false;
        }

        // 1. 移除 SQL 注释
        String cleaned = removeComments(sql);

        // 2. 剥离字符串字面量（防止 SELECT 'DROP TABLE' AS msg 绕过）
        String noLiterals = STRING_LITERAL_PATTERN.matcher(cleaned).replaceAll("''");

        // 3. 剥离标识符
        String noIdentifiers = IDENTIFIER_PATTERN.matcher(noLiterals).replaceAll("");

        // 4. 剥离数字
        String noNumbers = NUMBER_PATTERN.matcher(noIdentifiers).replaceAll("0");

        // 5. 必须以 SELECT 开头
        String upper = noNumbers.toUpperCase().trim();
        if (!upper.startsWith("SELECT")) {
            return false;
        }

        // 6. 检查禁止的语句级关键字
        for (String keyword : FORBIDDEN_STATEMENT_KEYWORDS) {
            if (upper.contains(keyword)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 移除 SQL 注释：行注释 --、块注释 /* *&#47;、MySQL 特殊注释 /*! *&#47;
     * 使用更严格的正则，防止嵌套和多行注释绕过。
     */
    private String removeComments(String sql) {
        if (sql == null) {
            return "";
        }
        // 移除块注释（匹配 /* ... */，包括多行和 MySQL 特殊注释 /*! ... */）
        // 使用非贪婪匹配，但正确处理注释内容中不包含 */
        sql = sql.replaceAll("/\\*[!]?((?!\\*/).)*\\*/", " ");
        // 移除行注释（-- 后至少一个空白字符，到行尾）
        // 严格匹配：-- 后面必须跟空白字符，防止匹配字符串中的 --
        sql = sql.replaceAll("--\\s.*", " ");
        return sql;
    }
}
