package com.epilogue.admin.modules.ai.query.structure;

import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 候选侧结构抽取器：从已生成的 SQL 解析出 {@link QuerySkeleton}。
 *
 * <p>在缓存写入阶段（LLM 生成之后）调用，把结构指纹随缓存条目一并预存；判定期只读不再解析，
 * 因此本抽取器的开销不计入命中判定成本。</p>
 *
 * <p>表名使用 JSqlParser 的 {@link TablesNamesFinder}（与 SqlSafetyValidator 一致，稳健）；
 * 聚合/分组/谓词/列采用在规范化 SQL 上的正则抽取——候选 SQL 均为单条只读 SELECT，
 * 正则抽取稳健且足以支撑判据二的近似结构比较。</p>
 *
 * @author epilogue
 */
@Component
public class SqlSkeletonExtractor {

    private static final Logger log = LoggerFactory.getLogger(SqlSkeletonExtractor.class);

    private static final Pattern STRING_LITERAL = Pattern.compile("'((?:[^'\\\\]|\\\\.)*)'", Pattern.DOTALL);
    private static final Pattern AGG_PATTERN =
            Pattern.compile("(?i)\\b(COUNT|SUM|AVG|MAX|MIN)\\s*\\(\\s*([^)]*?)\\s*\\)");
    private static final Pattern SELECT_LIST =
            Pattern.compile("(?is)\\bSELECT\\s+(?:DISTINCT\\s+)?(.+?)\\s+FROM\\b");
    private static final Pattern GROUP_BY =
            Pattern.compile("(?is)\\bGROUP\\s+BY\\s+(.+?)(?:\\bHAVING\\b|\\bORDER\\s+BY\\b|\\bLIMIT\\b|$)");
    private static final Pattern WHERE_CLAUSE =
            Pattern.compile("(?is)\\bWHERE\\s+(.+?)(?:\\bGROUP\\s+BY\\b|\\bHAVING\\b|\\bORDER\\s+BY\\b|\\bLIMIT\\b|$)");
    // 谓词：列 运算符 值（值可为带引号字符串、数字、或占位）
    private static final Pattern PREDICATE =
            Pattern.compile("(?i)([A-Za-z_][A-Za-z0-9_.]*)\\s*(>=|<=|!=|<>|=|>|<|\\bLIKE\\b|\\bIN\\b)\\s*('[^']*'|[0-9.]+|\\([^)]*\\))");
    private static final Pattern TIME_COL =
            Pattern.compile("(?i)(create_time|update_time|pay_time|\\w*date\\w*|\\w*time\\w*)");

    /**
     * 从 SQL 解析结构指纹。解析失败返回空骨架（不抛异常，避免影响写缓存主流程）。
     */
    public QuerySkeleton extract(String sql) {
        QuerySkeleton skeleton = new QuerySkeleton();
        if (sql == null || sql.isBlank()) {
            return skeleton;
        }
        try {
            // 表名：JSqlParser（稳健）
            try {
                Statement statement = CCJSqlParserUtil.parse(sql);
                for (String t : new TablesNamesFinder().getTables(statement)) {
                    skeleton.getTables().add(normalize(t));
                }
            } catch (Exception e) {
                // 解析失败时回退到正则提取表名
                Matcher fromM = Pattern.compile("(?i)\\bFROM\\s+([A-Za-z_][A-Za-z0-9_.]*)").matcher(sql);
                while (fromM.find()) {
                    skeleton.getTables().add(normalize(fromM.group(1)));
                }
            }

            // 剥离字符串字面量用于结构分析，但谓词值单独从原句提取
            String upperSafe = sql;

            // 聚合
            Matcher aggM = AGG_PATTERN.matcher(upperSafe);
            while (aggM.find()) {
                String func = aggM.group(1).toUpperCase(Locale.ROOT);
                String arg = normalize(aggM.group(2));
                // COUNT 的参数无语义（COUNT(id) 等价 COUNT(*)），统一归一化为 "COUNT"，
                // 与查询侧抽取保持一致，避免同义对因 COUNT(id) vs COUNT 而误判不一致。
                if ("COUNT".equals(func)) {
                    skeleton.getAggregations().add("COUNT");
                } else {
                    skeleton.getAggregations().add(arg.isBlank() || "*".equals(arg) ? func : func + "(" + arg + ")");
                }
            }

            // 投影列（去掉聚合包裹后的裸列）
            Matcher selM = SELECT_LIST.matcher(sql);
            if (selM.find()) {
                String list = selM.group(1);
                for (String item : list.split(",")) {
                    String col = stripAggWrap(item).trim();
                    // 去别名
                    col = col.replaceAll("(?i)\\s+AS\\s+.*$", "").trim();
                    if (!col.isBlank() && !"*".equals(col) && col.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
                        skeleton.getColumns().add(normalize(col));
                    }
                }
            }

            // 分组维度
            Matcher gbM = GROUP_BY.matcher(sql);
            if (gbM.find()) {
                for (String g : gbM.group(1).split(",")) {
                    String col = g.trim();
                    if (col.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
                        skeleton.getGroupBy().add(normalize(col));
                    }
                }
            }

            // 过滤谓词
            Matcher whereM = WHERE_CLAUSE.matcher(sql);
            if (whereM.find()) {
                String where = whereM.group(1);
                Matcher predM = PREDICATE.matcher(where);
                while (predM.find()) {
                    String col = normalize(predM.group(1));
                    String op = predM.group(2).toUpperCase(Locale.ROOT).trim();
                    String val = unquote(predM.group(3).trim());
                    skeleton.getPredicates().add(col + "|" + op + "|" + val);
                    // 时间范围：谓词命中时间列则登记
                    if (TIME_COL.matcher(col).matches()) {
                        skeleton.setTimeRange(col + ":filtered");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("SQL 结构抽取失败，返回已抽取部分: {}", e.getMessage());
        }
        return skeleton;
    }

    private String stripAggWrap(String item) {
        Matcher m = AGG_PATTERN.matcher(item);
        if (m.find()) {
            return m.group(2); // 返回聚合内的列
        }
        return item;
    }

    private String unquote(String v) {
        Matcher m = STRING_LITERAL.matcher(v);
        if (m.matches()) {
            return m.group(1);
        }
        return v.replace("'", "");
    }

    private String normalize(String s) {
        return s == null ? "" : s.replace("`", "").replace("\"", "").trim().toLowerCase(Locale.ROOT);
    }
}
