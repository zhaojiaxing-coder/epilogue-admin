package com.epilogue.admin.modules.ai.provider;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek-V3 能力提供方 — 负责 Text-to-SQL
 *
 * @author epilogue
 */
@Component
public class DeepSeekProvider {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekProvider.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final AiMetricsService metricsService;

    public DeepSeekProvider(@Value("${ai.deepseek.base-url}") String baseUrl,
                            @Value("${ai.deepseek.api-key}") String apiKey,
                            @Value("${ai.deepseek.model}") String model,
                            @Value("${ai.deepseek.timeout:60s}") Duration timeout,
                            ObjectMapper objectMapper,
                            AiMetricsService metricsService) {
        this.model = model;
        this.objectMapper = objectMapper;
        this.metricsService = metricsService;
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(timeout);
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * 生成 SQL（含重试）。
     * 仅对网络层异常（超时、连接失败）进行重试，4xx/5xx 业务异常不重试。
     *
     * @param question 自然语言问题
     * @param schemaContext 表结构上下文（DDL + 示例数据）
     * @return 生成的 SQL 语句
     */
    public String generateSql(String question, String schemaContext) {
        long startTime = System.currentTimeMillis();
        int maxAttempts = 2;
        Exception lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                String result = doGenerateSql(question, schemaContext);
                metricsService.recordLlmCall(model, true, System.currentTimeMillis() - startTime);
                return result;
            } catch (ServiceException e) {
                metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
                throw e; // 业务异常不重试
            } catch (ResourceAccessException e) {
                // 网络层异常：可重试
                lastException = e;
                if (attempt < maxAttempts) {
                    log.warn("DeepSeek API 网络异常，第{}次重试: {}", attempt, e.getMessage());
                }
            } catch (Exception e) {
                // 其他异常（如 4xx/5xx HTTP 状态码）：不可重试
                metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
                log.error("DeepSeek API 业务异常，不重试: {}", e.getMessage());
                throw new ServiceException(ErrorCode.AI_QUERY_FAILED,
                        "AI 查询服务异常: " + e.getMessage());
            }
        }
        metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
        log.error("DeepSeek API 调用失败，已重试{}次", maxAttempts, lastException);
        throw new ServiceException(ErrorCode.AI_QUERY_FAILED,
                "AI 查询服务暂时不可用，已重试" + maxAttempts + "次");
    }

    /**
     * 根据失败原因修复 SQL。修复结果仍需调用方再次执行安全校验。
     */
    public String repairSql(String question, String schemaContext, String failedSql, String errorReason) {
        long startTime = System.currentTimeMillis();
        try {
            String result = doRepairSql(question, schemaContext, failedSql, errorReason);
            metricsService.recordLlmCall(model, true, System.currentTimeMillis() - startTime);
            return result;
        } catch (ServiceException e) {
            metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
            throw e;
        } catch (Exception e) {
            metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
            log.error("DeepSeek SQL 修复失败: {}", e.getMessage());
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "SQL 自动修复失败: " + e.getMessage());
        }
    }

    /**
     * 基于查询结果生成前端可展示的数据洞察。
     *
     * @param question 用户原始问题
     * @param sql 生成并执行的 SQL
     * @param columns 返回列
     * @param rows 查询结果，调用方应传入裁剪后的样本行
     * @param chartType 推荐图表类型
     * @return 包含 summary/insights/suggestions/confidence 的 Map
     */
    public Map<String, Object> generateDataInsights(String question, String sql,
                                                     List<String> columns,
                                                     List<Map<String, Object>> rows,
                                                     String chartType) {
        Map<String, Object> requestBody = Map.of(
            "model", model,
            "messages", List.of(
                Map.of("role", "system", "content", buildInsightPrompt()),
                Map.of("role", "user", "content", buildInsightUserMessage(question, sql, columns, rows, chartType))
            ),
            "temperature", 0.2,
            "max_tokens", 900
        );

        String response = restClient.post()
                .uri("/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 洞察返回为空");
            }
            String content = choices.get(0).path("message").path("content").asText().trim();
            return parseInsightJson(content);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.warn("AI 洞察解析失败: {}", e.getMessage());
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 洞察解析失败");
        }
    }

    private String doGenerateSql(String question, String schemaContext) {
        String systemPrompt = buildSystemPrompt(schemaContext);
        String userMessage = "请将以下自然语言问题转换为 MySQL SQL 查询语句，只返回 SQL，不要任何解释：\n" + question;

        Map<String, Object> requestBody = Map.of(
            "model", model,
            "messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
            ),
            "temperature", 0.1,
            "max_tokens", 1024
        );

        String response = restClient.post()
                .uri("/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        JsonNode root;
        try {
            root = objectMapper.readTree(response);
        } catch (Exception e) {
            log.error("DeepSeek 响应解析失败: {}", response);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 返回了无法解析的响应");
        }

        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.size() == 0) {
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 服务返回异常，请稍后重试");
        }
        String sql = choices.get(0)
                .path("message").path("content").asText()
                .trim();

        // 清理 markdown 代码块标记
        sql = sql.replaceAll("```sql\\s*", "")
                 .replaceAll("```\\s*", "")
                 .trim();

        // 格式校验：必须以 SELECT 开头
        sql = validateAndCleanSql(sql);

        log.info("DeepSeek 生成 SQL: {}", sql);
        return sql;
    }

    private String doRepairSql(String question, String schemaContext, String failedSql, String errorReason) {
        String systemPrompt = buildSystemPrompt(schemaContext);
        String userMessage = """
                请修复下面这条 MySQL 查询 SQL。要求：
                1. 只返回修复后的 SELECT SQL，不要解释，不要 markdown。
                2. 必须遵守表结构上下文，只使用允许的表和字段。
                3. 需要规避失败原因中指出的问题。

                用户原始问题：%s
                失败 SQL：%s
                失败原因：%s
                """.formatted(question, failedSql, errorReason);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userMessage)
                ),
                "temperature", 0.05,
                "max_tokens", 1024
        );

        String response = restClient.post()
                .uri("/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 修复 SQL 返回为空");
            }
            String sql = choices.get(0)
                    .path("message").path("content").asText()
                    .replaceAll("```sql\\s*", "")
                    .replaceAll("```\\s*", "")
                    .trim();
            sql = validateAndCleanSql(sql);
            log.info("DeepSeek 修复 SQL: {}", sql);
            return sql;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("DeepSeek SQL 修复响应解析失败: {}", response);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 修复 SQL 返回了无法解析的响应");
        }
    }

    /**
     * 校验 LLM 返回的 SQL 格式
     */
    private String validateAndCleanSql(String rawSql) {
        if (rawSql == null || rawSql.isBlank()) {
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "AI 返回了空响应，请换一种方式提问");
        }
        String cleaned = rawSql.trim();
        if (!cleaned.toUpperCase().startsWith("SELECT")) {
            log.warn("AI 返回了非 SELECT 语句: {}", cleaned);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED,
                    "AI 无法生成有效查询，请换一种方式提问");
        }
        return cleaned;
    }

    private String buildSystemPrompt(String schemaContext) {
        return """
            你是一个 MySQL SQL 专家。根据以下数据库表结构，将用户的自然语言问题转换为 MySQL SQL 查询。
            规则：
            1. 只生成 SELECT 查询，禁止 INSERT/UPDATE/DELETE/DROP 等写操作
            2. 使用 LIMIT 限制返回行数，最多 500 行
            3. 只返回纯 SQL 语句，不要任何解释或 markdown 格式
            4. 如果问题无法转换为 SQL，返回：SELECT '无法理解该问题，请换一种方式提问' AS message;

            数据库表结构：
            %s
            """.formatted(schemaContext);
    }

    private String buildInsightPrompt() {
        return """
            你是一个后台管理系统的数据分析助手。请基于用户问题、SQL 和查询结果样本，生成适合前端展示的数据洞察。
            要求：
            1. 只返回 JSON，不要 markdown，不要解释文本。
            2. JSON 字段固定为：summary(string), insights(array<string>), suggestions(array<string>), confidence(number)。
            3. summary 控制在 80 字以内，适合作为结果卡片标题下的摘要。
            4. insights 给出 2-4 条可读性强的关键发现，避免编造样本外数据。
            5. suggestions 给出 2-3 条用户下一步可以点击追问的问题。
            6. confidence 取值 0-1；结果为空或样本不足时降低置信度。
            """;
    }

    private String buildInsightUserMessage(String question, String sql,
                                           List<String> columns,
                                           List<Map<String, Object>> rows,
                                           String chartType) {
        try {
            return """
                用户问题：%s
                推荐图表：%s
                SQL：%s
                列：%s
                查询结果样本：%s
                """.formatted(
                    question,
                    chartType,
                    sql,
                    objectMapper.writeValueAsString(columns),
                    objectMapper.writeValueAsString(rows)
                );
        } catch (Exception e) {
            return "用户问题：" + question + "\nSQL：" + sql + "\n推荐图表：" + chartType;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseInsightJson(String content) throws IOException {
        String cleaned = content
                .replaceAll("```json\\s*", "")
                .replaceAll("```\\s*", "")
                .trim();
        Map<String, Object> raw = objectMapper.readValue(cleaned, Map.class);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", String.valueOf(raw.getOrDefault("summary", "已完成查询，结果可用于进一步分析。")));
        result.put("insights", normalizeStringList(raw.get("insights")));
        result.put("suggestions", normalizeStringList(raw.get("suggestions")));
        result.put("confidence", normalizeConfidence(raw.get("confidence")));
        return result;
    }

    private List<String> normalizeStringList(Object value) {
        List<String> list = new ArrayList<>();
        if (value instanceof List<?> values) {
            for (Object item : values) {
                if (item != null && !String.valueOf(item).isBlank()) {
                    list.add(String.valueOf(item));
                }
            }
        }
        return list;
    }

    private double normalizeConfidence(Object value) {
        if (value instanceof Number number) {
            return clampConfidence(number.doubleValue());
        }
        if (value != null) {
            try {
                return clampConfidence(Double.parseDouble(String.valueOf(value)));
            } catch (NumberFormatException ignored) {
                return 0.6;
            }
        }
        return 0.6;
    }

    private double clampConfidence(double value) {
        if (value < 0) {
            return 0;
        }
        if (value > 1) {
            return 1;
        }
        return value;
    }
}
