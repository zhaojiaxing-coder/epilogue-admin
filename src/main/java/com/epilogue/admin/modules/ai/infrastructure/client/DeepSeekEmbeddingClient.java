package com.epilogue.admin.modules.ai.infrastructure.client;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek Embedding API 客户端 — 生成文本向量用于语义相似度匹配
 *
 * @author epilogue
 */
@Component
public class DeepSeekEmbeddingClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekEmbeddingClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public DeepSeekEmbeddingClient(
            @Value("${ai.deepseek.embedding.base-url}") String baseUrl,
            @Value("${ai.deepseek.embedding.api-key}") String apiKey,
            @Value("${ai.deepseek.embedding.model:deepseek-chat}") String model,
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
     * 生成文本向量
     * @param text 输入文本
     * @return 向量（List<Double>）
     */
    public List<Double> embed(String text) {
        Map<String, Object> requestBody = Map.of(
            "model", model,
            "input", text
        );

        try {
            String response = restClient.post()
                    .uri("/v1/embeddings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode data = root.path("data");
            if (!data.isArray() || data.size() == 0) {
                throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "Embedding API 返回空结果");
            }

            JsonNode embedding = data.get(0).path("embedding");
            List<Double> vector = new ArrayList<>();
            for (JsonNode node : embedding) {
                vector.add(node.asDouble());
            }
            log.debug("Embedding 生成成功: dimension={}", vector.size());
            return vector;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("DeepSeek Embedding API 调用失败", e);
            throw new ServiceException(ErrorCode.AI_QUERY_FAILED, "向量生成失败: " + e.getMessage());
        }
    }
}
