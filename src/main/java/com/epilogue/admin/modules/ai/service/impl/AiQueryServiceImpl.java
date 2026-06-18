package com.epilogue.admin.modules.ai.service.impl;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.modules.ai.infrastructure.ChartTypeDetector;
import com.epilogue.admin.modules.ai.infrastructure.SchemaContextProvider;
import com.epilogue.admin.modules.ai.infrastructure.cache.AiQueryCacheService;
import com.epilogue.admin.modules.ai.infrastructure.client.DeepSeekClient;
import com.epilogue.admin.modules.ai.infrastructure.metrics.AiMetricsService;
import com.epilogue.admin.modules.ai.mapper.AiQueryHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiQueryHistory;
import com.epilogue.admin.modules.ai.model.AiQueryResult;
import com.epilogue.admin.modules.ai.service.AiQueryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SetOperationList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * AI 查询服务实现 — 三层缓存策略
 *
 * @author epilogue
 */
@Service
public class AiQueryServiceImpl implements AiQueryService {

    private static final Logger log = LoggerFactory.getLogger(AiQueryServiceImpl.class);

    private final DeepSeekClient deepSeekClient;
    private final AiQueryCacheService cacheService;
    private final com.epilogue.admin.modules.ai.infrastructure.SqlSafetyValidator sqlSafetyValidator;
    private final SchemaContextProvider schemaContextProvider;
    private final ChartTypeDetector chartTypeDetector;
    private final AiQueryHistoryMapper historyMapper;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate readOnlyJdbcTemplate;
    private final AiMetricsService metricsService;

    @Value("${ai.nl2sql.cache.max-results:500}")
    private int maxResults;

    public AiQueryServiceImpl(DeepSeekClient deepSeekClient,
                              AiQueryCacheService cacheService,
                              com.epilogue.admin.modules.ai.infrastructure.SqlSafetyValidator sqlSafetyValidator,
                              SchemaContextProvider schemaContextProvider,
                              ChartTypeDetector chartTypeDetector,
                              AiQueryHistoryMapper historyMapper,
                              ObjectMapper objectMapper,
                              @Qualifier("readOnlyJdbcTemplate") JdbcTemplate readOnlyJdbcTemplate,
                              AiMetricsService metricsService) {
        this.deepSeekClient = deepSeekClient;
        this.cacheService = cacheService;
        this.sqlSafetyValidator = sqlSafetyValidator;
        this.schemaContextProvider = schemaContextProvider;
        this.chartTypeDetector = chartTypeDetector;
        this.historyMapper = historyMapper;
        this.objectMapper = objectMapper;
        this.readOnlyJdbcTemplate = readOnlyJdbcTemplate;
        this.metricsService = metricsService;
    }

    @Override
    public AiQueryResult query(String question) {
        long startTime = System.currentTimeMillis();
        String trimmedQuestion = question.trim();
        String questionHash = AiQueryCacheService.sha256(trimmedQuestion);

        // === 第 1 层：精确匹配缓存 ===
        Optional<AiQueryResult> exactHit = cacheService.findByExactMatch(questionHash);
        if (exactHit.isPresent()) {
            AiQueryResult result = exactHit.get();
            result.setCacheLevel("EXACT");
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            metricsService.recordCacheHit("EXACT");
            return result;
        }

        // === 第 2 层：语义相似度缓存 ===
        Optional<AiQueryResult> semanticHit = cacheService.findBySemanticSimilarity(trimmedQuestion);
        if (semanticHit.isPresent()) {
            AiQueryResult result = semanticHit.get();
            result.setCacheLevel("SEMANTIC");
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            metricsService.recordCacheHit("SEMANTIC");
            return result;
        }

        // === 第 3 层：LLM 实时生成 ===
        metricsService.recordCacheMiss();
        String schemaContext = schemaContextProvider.getSchemaContext();
        String sql = deepSeekClient.generateSql(trimmedQuestion, schemaContext);

        // SQL 安全校验
        if (!sqlSafetyValidator.validate(sql)) {
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "生成的 SQL 不安全，已被拦截");
        }

        // 强制追加 LIMIT（防止 LLM 不听话）
        sql = ensureLimit(sql);

        // 执行 SQL（使用只读数据源）
        List<Map<String, Object>> rows;
        List<String> columns;
        try {
            rows = readOnlyJdbcTemplate.queryForList(sql);
            if (rows.size() > maxResults) {
                rows = rows.subList(0, maxResults);
            }
            columns = rows.isEmpty() ? List.of() : new ArrayList<>(rows.get(0).keySet());
        } catch (Exception e) {
            log.error("SQL 执行失败: {}", sql, e);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "查询执行失败: " + e.getMessage());
        }

        // 推断图表类型
        String chartType = chartTypeDetector.detect(sql);

        // 构建结果
        AiQueryResult result = AiQueryResult.of(
                trimmedQuestion, sql, rows, columns, chartType, "LLM",
                System.currentTimeMillis() - startTime);

        // 缓存结果（精确匹配 + 语义相似度两层）
        cacheService.save(questionHash, result, "EXACT");
        String normalizedHash = AiQueryCacheService.sha256(
                trimmedQuestion.toLowerCase().replaceAll("\\s+", " ").trim());
        cacheService.save(normalizedHash, result, "SEMANTIC");

        // 保存 pgvector 向量（异步写入，失败不影响主流程）
        cacheService.saveEmbedding(questionHash, trimmedQuestion, result);

        // 保存查询历史
        saveHistory(trimmedQuestion, sql, rows, chartType, "LLM");

        return result;
    }

    /**
     * 确保 SQL 包含 LIMIT 子句，防止全表扫描。
     * 使用 JSqlParser 解析后检查，避免正则误匹配。
     */
    private String ensureLimit(String sql) {
        try {
            Statement statement = CCJSqlParserUtil.parse(sql);
            if (!(statement instanceof Select select)) {
                throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "生成的 SQL 不是有效的 SELECT 语句");
            }

            boolean hasLimit = false;
            if (select.getSelectBody() instanceof PlainSelect plainSelect) {
                hasLimit = plainSelect.getLimit() != null;
            } else if (select.getSelectBody() instanceof SetOperationList setOpList) {
                // UNION 等集合操作：检查最外层的 LIMIT
                hasLimit = setOpList.getLimit() != null;
            }

            if (!hasLimit) {
                return sql + " LIMIT " + maxResults;
            }
            return sql;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.warn("SQL LIMIT 检查失败，fallback 到字符串追加: {}", sql, e);
            // Fallback：如果解析失败，保守地追加 LIMIT
            return sql + " LIMIT " + maxResults;
        }
    }

    private void saveHistory(String question, String sql, List<Map<String, Object>> rows, String chartType, String cacheLevel) {
        try {
            // 裁剪结果：只保存前 20 行
            List<Map<String, Object>> trimmedRows = rows.size() > 20
                    ? rows.subList(0, 20) : rows;

            AiQueryHistory history = new AiQueryHistory();
            history.setUserId(SecurityUtils.getUserId());
            history.setQueryText(question);
            history.setGeneratedSql(sql);
            history.setQueryResult(objectMapper.writeValueAsString(trimmedRows));
            history.setChartType(chartType);
            history.setCacheLevel(cacheLevel);
            historyMapper.insert(history);
        } catch (Exception e) {
            log.warn("保存 AI 查询历史失败: {}", e.getMessage());
        }
    }
}
