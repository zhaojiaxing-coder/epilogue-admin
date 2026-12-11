package com.epilogue.admin.modules.ai.query;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;
import net.sf.jsqlparser.statement.select.Limit;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL 安全校验服务 — 基于 JSqlParser AST 的只读白名单闸门。
 *
 * @author epilogue
 */
@Component
public class SqlSafetyValidator {

    private static final Set<String> ALLOWED_TABLES = AiDataCatalog.queryableTables();

    private static final Set<String> FORBIDDEN_COLUMNS = AiDataCatalog.forbiddenColumns();

    private static final Set<String> FORBIDDEN_SCHEMAS = Set.of(
            "information_schema",
            "mysql",
            "performance_schema",
            "sys"
    );

    private static final Set<String> FORBIDDEN_FUNCTIONS = Set.of(
            "SLEEP",
            "BENCHMARK",
            "LOAD_FILE",
            "INTO_OUTFILE",
            "INTO_DUMPFILE",
            "UUID_SHORT",
            "GET_LOCK",
            "RELEASE_LOCK",
            "IS_FREE_LOCK",
            "IS_USED_LOCK"
    );

    /** 匹配字符串字面量的正则（单引号包围的内容）。 */
    private static final Pattern STRING_LITERAL_PATTERN = Pattern.compile("'(?:[^'\\\\]|\\\\.)*'", Pattern.DOTALL);

    /** 匹配 SQL 函数调用名。 */
    private static final Pattern FUNCTION_PATTERN = Pattern.compile("\\b([A-Za-z_][A-Za-z0-9_]*)\\s*\\(");

    @Value("${ai.nl2sql.cache.max-results:500}")
    private int maxResults;

    /**
     * 兼容旧调用方：只返回是否通过校验。
     *
     * @param sql 待校验 SQL
     * @return 校验通过返回 true
     */
    public boolean validate(String sql) {
        return validateAndNormalize(sql).valid();
    }

    /**
     * 校验并规范化 SQL：只允许单条 SELECT、白名单表访问，并强制 LIMIT 上限。
     *
     * @param sql 待校验 SQL
     * @return 结构化校验结果
     */
    public ValidationResult validateAndNormalize(String sql) {
        if (sql == null || sql.isBlank()) {
            return ValidationResult.invalid("SQL 不能为空");
        }

        String cleaned = removeComments(sql).trim();
        String withoutLiterals = STRING_LITERAL_PATTERN.matcher(cleaned).replaceAll("''");
        if (withoutLiterals.contains(";")) {
            return ValidationResult.invalid("禁止多语句或分号拼接");
        }

        String upper = withoutLiterals.toUpperCase(Locale.ROOT);
        if (upper.contains("INTO OUTFILE") || upper.contains("INTO DUMPFILE")) {
            return ValidationResult.invalid("禁止 SELECT INTO 文件导出");
        }

        // 只读查询不应持有行锁：FOR UPDATE / LOCK IN SHARE MODE 会阻塞正常业务写入。
        if (Pattern.compile("(?i)\\bfor\\s+update\\b").matcher(withoutLiterals).find()
                || Pattern.compile("(?i)\\block\\s+in\\s+share\\s+mode\\b").matcher(withoutLiterals).find()) {
            return ValidationResult.invalid("禁止查询语句持有行锁");
        }

        if (containsSelectAll(withoutLiterals)) {
            return ValidationResult.invalid("禁止使用 SELECT *，请显式选择字段");
        }

        for (String column : FORBIDDEN_COLUMNS) {
            if (Pattern.compile("(?i)(^|[^A-Za-z0-9_])" + Pattern.quote(column) + "([^A-Za-z0-9_]|$)")
                    .matcher(withoutLiterals)
                    .find()) {
                return ValidationResult.invalid("禁止查询敏感字段: " + column);
            }
        }

        for (String function : findFunctions(withoutLiterals)) {
            if (FORBIDDEN_FUNCTIONS.contains(function)) {
                return ValidationResult.invalid("禁止使用危险函数: " + function);
            }
        }

        try {
            Statements statements = CCJSqlParserUtil.parseStatements(cleaned);
            if (statements.size() != 1) {
                return ValidationResult.invalid("只允许单条 SQL 语句");
            }

            Statement statement = statements.get(0);
            if (!(statement instanceof Select select)) {
                return ValidationResult.invalid("只允许 SELECT 查询语句");
            }

            ValidationResult tableValidation = validateTables(statement);
            if (!tableValidation.valid()) {
                return tableValidation;
            }

            normalizeLimit(select);
            return ValidationResult.valid(select.toString());
        } catch (JSQLParserException e) {
            return ValidationResult.invalid("SQL 解析失败，已拒绝执行");
        } catch (RuntimeException e) {
            return ValidationResult.invalid("SQL 安全校验失败: " + e.getMessage());
        }
    }

    private ValidationResult validateTables(Statement statement) {
        Set<String> tables = new TablesNamesFinder().getTables(statement);
        for (String rawTable : tables) {
            String normalized = normalizeIdentifier(rawTable);
            if (normalized.isBlank()) {
                continue;
            }

            String[] parts = normalized.split("\\.");
            if (parts.length > 1) {
                String schema = parts[parts.length - 2];
                if (FORBIDDEN_SCHEMAS.contains(schema)) {
                    return ValidationResult.invalid("禁止访问系统库: " + schema);
                }
            }

            String tableName = parts[parts.length - 1];
            if (!ALLOWED_TABLES.contains(tableName)) {
                return ValidationResult.invalid("禁止访问未授权表: " + rawTable);
            }
        }
        return ValidationResult.valid(null);
    }

    private void normalizeLimit(Select select) {
        Limit limit = select.getLimit();
        if (limit == null || limit.isLimitAll() || limit.isLimitNull()) {
            select.setLimit(buildLimit(maxResults));
            return;
        }

        Expression rowCount = limit.getRowCount();
        if (rowCount == null) {
            limit.setRowCount(new LongValue(maxResults));
            return;
        }

        if (rowCount instanceof LongValue longValue) {
            long current = longValue.getValue();
            if (current <= 0 || current > maxResults) {
                limit.setRowCount(new LongValue(maxResults));
            }
            return;
        }

        throw new IllegalArgumentException("LIMIT 必须是数字常量");
    }

    private Limit buildLimit(long rowCount) {
        Limit limit = new Limit();
        limit.setRowCount(new LongValue(rowCount));
        return limit;
    }

    private Set<String> findFunctions(String sqlWithoutLiterals) {
        Set<String> functions = new LinkedHashSet<>();
        Matcher matcher = FUNCTION_PATTERN.matcher(sqlWithoutLiterals);
        while (matcher.find()) {
            functions.add(matcher.group(1).toUpperCase(Locale.ROOT));
        }
        return functions;
    }

    private boolean containsSelectAll(String sqlWithoutLiterals) {
        return Pattern.compile("(?i)\\bselect\\s+(?:distinct\\s+)?(?:[A-Za-z_][A-Za-z0-9_]*\\s*\\.\\s*)?\\*")
                .matcher(sqlWithoutLiterals)
                .find();
    }

    /**
     * 移除 SQL 注释：行注释 --、块注释 /* *&#47;、MySQL 特殊注释 /*! *&#47;。
     */
    private String removeComments(String sql) {
        if (sql == null) {
            return "";
        }
        sql = sql.replaceAll("/\\*[!]?((?!\\*/).)*\\*/", " ");
        sql = sql.replaceAll("--\\s.*", " ");
        return sql;
    }

    private String normalizeIdentifier(String value) {
        return value == null ? "" : value
                .replace("`", "")
                .replace("\"", "")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    /**
     * SQL 安全校验结构化结果。
     *
     * @param valid 校验是否通过
     * @param normalizedSql 规范化后的 SQL
     * @param reason 拦截原因
     */
    public record ValidationResult(boolean valid, String normalizedSql, String reason) {
        public static ValidationResult valid(String normalizedSql) {
            return new ValidationResult(true, normalizedSql, null);
        }

        public static ValidationResult invalid(String reason) {
            return new ValidationResult(false, null, reason);
        }
    }
}
