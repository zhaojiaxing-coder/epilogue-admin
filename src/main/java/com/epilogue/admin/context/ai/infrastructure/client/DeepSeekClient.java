package com.epilogue.admin.context.ai.infrastructure.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * DeepSeek-V3 API 客户端 — 负责 Text-to-SQL
 *
 * @author epilogue
 */
@Slf4j
@Component
public class DeepSeekClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public DeepSeekClient(@Value("${ai.deepseek.base-url}") String baseUrl,
                          @Value("${ai.deepseek.api-key}") String apiKey,
                          @Value("${ai.deepseek.model}") String model,
                          ObjectMapper objectMapper) {
        this.model = model;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    /**
     * 生成 SQL
     * @param question 自然语言问题
     * @param schemaContext 表结构上下文（DDL + 示例数据）
     * @return 生成的 SQL 语句
     */
    public String generateSql(String question, String schemaContext) {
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

        try {
            String response = restClient.post()
                    .uri("/v1/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.size() == 0) {
                throw new RuntimeException("AI 服务返回异常，请稍后重试");
            }
            String sql = choices.get(0)
                    .path("message").path("content").asText()
                    .trim();

            // 清理 markdown 代码块标记
            sql = sql.replaceAll("```sql\\s*", "")
                     .replaceAll("```\\s*", "")
                     .trim();

            log.info("DeepSeek 生成 SQL: {}", sql);
            return sql;
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败", e);
            throw new RuntimeException("AI 查询服务暂时不可用，请稍后重试", e);
        }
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
