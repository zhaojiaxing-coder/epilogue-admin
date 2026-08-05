package com.epilogue.admin.modules.ai.query.structure;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 查询语义词典：字段/枚举值/聚合/时间的中文同义词映射。
 *
 * <p>供 {@link IntentSkeletonExtractor} 从自然语言查询本地抽取结构槽位使用（零 LLM）。
 * 词典围绕实验业务表 biz_order 及常见系统表设计，是双判据算法 q 侧结构抽取的知识来源；
 * 与 {@link com.epilogue.admin.modules.ai.query.AiDataCatalog} 的安全白名单互补
 * （后者管"能不能查"，本词典管"自然语言说的是哪个字段/取值"）。</p>
 *
 * <p>覆盖度是本方法的已知局限：口语化或词典未覆盖的表达会抽取失败，
 * 由 IntentSkeletonExtractor 的置信度机制触发降级（仅判据一）。</p>
 *
 * @author epilogue
 */
public final class QuerySemanticDictionary {

    private QuerySemanticDictionary() {
    }

    /** 聚合词 → 聚合函数。 */
    public static final Map<String, String> AGGREGATION_WORDS = Map.ofEntries(
            Map.entry("总额", "SUM"), Map.entry("合计", "SUM"), Map.entry("总和", "SUM"), Map.entry("总金额", "SUM"),
            Map.entry("总量", "SUM"), Map.entry("求和", "SUM"),
            Map.entry("数量", "COUNT"), Map.entry("多少", "COUNT"), Map.entry("总数", "COUNT"),
            Map.entry("个数", "COUNT"), Map.entry("有几", "COUNT"), Map.entry("条数", "COUNT"),
            Map.entry("平均", "AVG"), Map.entry("均值", "AVG"), Map.entry("平均值", "AVG"),
            Map.entry("最大", "MAX"), Map.entry("最高", "MAX"),
            Map.entry("最小", "MIN"), Map.entry("最低", "MIN")
    );

    /** 字段中文同义词 → 列名（biz_order 及通用）。 */
    public static final Map<String, String> COLUMN_WORDS = Map.ofEntries(
            Map.entry("金额", "amount"), Map.entry("销售额", "amount"), Map.entry("销售", "amount"),
            Map.entry("营收", "amount"), Map.entry("成交额", "amount"),
            Map.entry("数量", "quantity"), Map.entry("件数", "quantity"),
            Map.entry("分类", "category"), Map.entry("类别", "category"), Map.entry("品类", "category"),
            Map.entry("地区", "region"), Map.entry("区域", "region"), Map.entry("地域", "region"),
            Map.entry("状态", "status"),
            Map.entry("渠道", "channel"),
            Map.entry("客户", "customer_name"), Map.entry("客户名", "customer_name"),
            Map.entry("下单时间", "create_time"), Map.entry("创建时间", "create_time"),
            Map.entry("支付时间", "pay_time"), Map.entry("付款时间", "pay_time")
    );

    /** 枚举值同义词 → (列名, 规范取值)。用于消歧"已完成/已取消"等落到 status 的不同取值。 */
    public static final Map<String, String[]> ENUM_WORDS = Map.ofEntries(
            // status
            Map.entry("已完成", new String[]{"status", "已完成"}),
            Map.entry("完成", new String[]{"status", "已完成"}),
            Map.entry("已取消", new String[]{"status", "已取消"}),
            Map.entry("取消", new String[]{"status", "已取消"}),
            Map.entry("进行中", new String[]{"status", "进行中"}),
            Map.entry("待付款", new String[]{"status", "待付款"}),
            Map.entry("待支付", new String[]{"status", "待付款"}),
            Map.entry("已退款", new String[]{"status", "已退款"}),
            Map.entry("退款", new String[]{"status", "已退款"}),
            // channel
            Map.entry("线上", new String[]{"channel", "线上"}),
            Map.entry("线下", new String[]{"channel", "线下"}),
            // region
            Map.entry("华东", new String[]{"region", "华东"}),
            Map.entry("华北", new String[]{"region", "华北"}),
            Map.entry("华南", new String[]{"region", "华南"}),
            Map.entry("西部", new String[]{"region", "西部"}),
            // category
            Map.entry("数码", new String[]{"category", "数码"}),
            Map.entry("家电", new String[]{"category", "家电"}),
            Map.entry("服饰", new String[]{"category", "服饰"}),
            Map.entry("食品", new String[]{"category", "食品"})
    );

    /** 分组触发词（配合"各/按 XX"识别 GROUP BY 维度）。 */
    public static final List<String> GROUP_TRIGGERS = List.of("各", "按", "分组", "分别", "每个", "每一");

    /** 时间范围词 → 归一化标识。 */
    public static final Map<String, String> TIME_WORDS = Map.ofEntries(
            Map.entry("本月", "this_month"), Map.entry("这个月", "this_month"), Map.entry("当月", "this_month"),
            Map.entry("上月", "last_month"), Map.entry("上个月", "last_month"),
            Map.entry("本周", "this_week"), Map.entry("这周", "this_week"),
            Map.entry("今天", "today"), Map.entry("昨天", "yesterday"),
            Map.entry("今年", "this_year"), Map.entry("去年", "last_year"),
            Map.entry("近7天", "last_7d"), Map.entry("近七天", "last_7d"),
            Map.entry("近30天", "last_30d"), Map.entry("近三十天", "last_30d")
    );

    /** 默认业务表（当查询未显式提及表时的兜底，实验主表）。 */
    public static final String DEFAULT_TABLE = "biz_order";

    public static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }
}
