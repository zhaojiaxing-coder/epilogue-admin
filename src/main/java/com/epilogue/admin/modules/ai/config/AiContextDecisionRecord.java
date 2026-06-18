package com.epilogue.admin.modules.ai.config;

/**
 * AI 功能集成 — 架构决策记录 (ADR)
 *
 * <h2>决策背景</h2>
 * 在通用后台管理系统（epilogue-admin）中集成 AI 能力，提升系统的智能化水平，
 * 同时为毕业设计论文提供学术研究价值。
 *
 * <h2>决策清单</h2>
 *
 * <h3>1. AI 方向：B+E 组合</h3>
 * <ul>
 *   <li><b>B — NL2SQL 自然语言查询</b>：用户用自然语言查询数据库，系统自动转 SQL 并返回结果</li>
 *   <li><b>E — 多模态文件理解</b>：上传图片/PDF 后自动 OCR、内容描述、摘要生成</li>
 * </ul>
 *
 * <h3>2. 大模型选型：混合方案</h3>
 * <ul>
 *   <li><b>DeepSeek-V3</b>：负责 Text-to-SQL（Spider/BIRD 基准表现顶级，成本极低）</li>
 *   <li><b>Qwen-VL-Max</b>：负责多模态文件理解（图片 OCR + PDF 摘要，中文多模态最强）</li>
 * </ul>
 *
 * <h3>3. NL2SQL 查询范围：4 张核心表</h3>
 * <ul>
 *   <li>table_data — 业务演示数据</li>
 *   <li>sys_user — 系统用户</li>
 *   <li>sys_operation_log — 操作审计日志</li>
 *   <li>sys_file — 文件管理</li>
 * </ul>
 * 论文可写"可扩展架构"，实验可对比不同表数量下的准确率变化。
 *
 * <h3>4. 多模态文件类型：图片 + PDF</h3>
 * Qwen-VL 原生支持，无需额外文档解析库。覆盖 OCR、内容描述、PDF 摘要三个子任务。
 *
 * <h3>5. MVC 架构：ai 模块迁移到 modules/ai/ 标准结构</h3>
 * 从 DDD 分层（interfaces/application/domain/infrastructure）迁移到标准 MVC 分层
 * （controller/service/model/mapper/dto/infrastructure），与其他模块保持一致。
 *
 * <h3>6. 缓存策略：混合三层策略</h3>
 * <ol>
 *   <li><b>精确匹配</b>：用户输入 hash → Redis 查 SQL+结果（命中直接返回）</li>
 *   <li><b>语义相似度</b>：embedding 向量相似度匹配（语义相近的问题命中同一缓存）</li>
 *   <li><b>LLM 实时生成</b>：前两层 miss → 调 DeepSeek 生成 SQL → 执行 → 缓存结果</li>
 * </ol>
 * 论文可对比三种策略的命中率和响应延迟。
 *
 * <h3>7. 结果可视化：智能图表推荐</h3>
 * 基于 SQL 关键词自动推断图表类型：
 * <ul>
 *   <li>GROUP BY + COUNT/SUM → 柱状图</li>
 *   <li>时间趋势 GROUP BY date → 折线图</li>
 *   <li>单列占比 → 饼图</li>
 *   <li>默认 → 表格</li>
 * </ul>
 *
 * <h2>架构预览</h2>
 * <pre>
 * modules/ai/
 * ├── controller/          # AiFileController, AiQueryController, AiQueryHistoryController
 * ├── service/             # AiFileService, AiQueryService, AiQueryHistoryService + impl
 * ├── model/               # AiQueryResult, AiFileAnalysisResult, AiQueryHistory (@TableName)
 * ├── mapper/              # AiQueryHistoryMapper (MyBatis-Plus)
 * ├── dto/                 # Nl2SqlRequest, Nl2SqlResponseVo, FileAnalysisResponseVo, Nl2SqlDTO
 * └── infrastructure/      # DeepSeekClient, QwenVLClient, EmbeddingClient, CacheService, Metrics
 * </pre>
 *
 * <h2>论文可写章节</h2>
 * <ol>
 *   <li>基于大语言模型的自然语言数据库查询（Text-to-SQL + Schema Linking）</li>
 *   <li>混合缓存策略对 NL2SQL 系统响应延迟的影响（精确/语义/LLM 三层对比）</li>
 *   <li>NL2SQL 查询结果的可视化自适应呈现（图表类型智能推断）</li>
 *   <li>基于多模态大模型的文档智能分析（图片 OCR + PDF 摘要）</li>
 *   <li>MVC 分层架构下 AI 能力的模块化集成方法</li>
 * </ol>
 *
 * @author epilogue-admin
 * @since 2026-06-17
 */
public final class AiContextDecisionRecord {

    private AiContextDecisionRecord() {
        // 工具类，禁止实例化
    }

    public static final String CONTEXT_NAME = "ai";
    public static final String NL2SQL_MODEL = "DeepSeek-V3";
    public static final String MULTIMODAL_MODEL = "Qwen-VL-Max";

    /** NL2SQL 支持的数据库表 */
    public static final String[] NL2SQL_TABLES = {
        "table_data",
        "sys_user",
        "sys_operation_log",
        "sys_file"
    };

    /** 多模态支持的文件类型 */
    public static final String[] MULTIMODAL_FILE_TYPES = {
        "image/png", "image/jpeg", "image/jpg", "image/gif", "image/webp",
        "application/pdf"
    };

    /** 缓存策略层级 */
    public enum CacheLevel {
        /** 精确匹配 — 用户输入 hash → Redis */
        EXACT,
        /** 语义相似度 — embedding 向量匹配 */
        SEMANTIC,
        /** LLM 实时生成 — DeepSeek Text-to-SQL */
        LLM
    }

    /** 图表类型推断 */
    public enum ChartType {
        TABLE,    // 默认表格
        BAR,      // 柱状图（GROUP BY + 聚合）
        LINE,     // 折线图（时间趋势）
        PIE       // 饼图（单列占比）
    }
}
