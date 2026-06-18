package com.epilogue.admin.modules.ai.infrastructure.client;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.ai.infrastructure.metrics.AiMetricsService;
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
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek-V3 API 客户端 — 负责 Text-to-SQL
 *
 * @author epilogue
 */
@Component
public class DeepSeekClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final AiMetricsService metricsService;

    public DeepSeekClient(@Value("${ai.deepseek.base-url}") String baseUrl,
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
            } catch (ResourceAccessException | SocketTimeoutException | IOException e) {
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
}
