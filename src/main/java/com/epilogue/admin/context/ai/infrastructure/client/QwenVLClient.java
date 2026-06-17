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
 * Qwen-VL-Max API 客户端 — 负责多模态文件理解
 *
 * @author epilogue
 */
@Slf4j
@Component
public class QwenVLClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public QwenVLClient(@Value("${ai.qwen-vl.base-url}") String baseUrl,
                        @Value("${ai.qwen-vl.api-key}") String apiKey,
                        @Value("${ai.qwen-vl.model}") String model,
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
     * 分析文件（图片 OCR + 描述，PDF 摘要）
     * @param base64Content 文件 Base64 编码内容
     * @param mimeType 文件 MIME 类型
     * @param fileName 文件名
     * @return 分析结果 JSON
     */
    public JsonNode analyzeFile(String base64Content, String mimeType, String fileName) {
        String prompt = buildPrompt(fileName, mimeType);

        List<Map<String, Object>> content = List.of(
            Map.of("type", "image_url", "image_url",
                Map.of("url", "data:" + mimeType + ";base64," + base64Content)),
            Map.of("type", "text", "text", prompt)
        );

        Map<String, Object> requestBody = Map.of(
            "model", model,
            "messages", List.of(
                Map.of("role", "user", "content", content)
            ),
            "temperature", 0.1,
            "max_tokens", 2048
        );

        try {
            String response = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            return objectMapper.readTree(response);
        } catch (Exception e) {
            log.error("Qwen-VL API 调用失败", e);
            throw new RuntimeException("AI 文件分析服务暂时不可用，请稍后重试", e);
        }
    }

    private String buildPrompt(String fileName, String mimeType) {
        if (mimeType != null && mimeType.equals("application/pdf")) {
            return """
                请分析这份 PDF 文档，并按以下 JSON 格式返回结果（只返回 JSON，不要其他内容）：
                {
                  "ocrText": "文档中的文字内容（如有）",
                  "description": "对文档内容的详细描述",
                  "summary": "文档的简短摘要（100字以内）"
                }
                """;
        } else {
            return """
                请分析这张图片，并按以下 JSON 格式返回结果（只返回 JSON，不要其他内容）：
                {
                  "ocrText": "图片中的文字内容（OCR识别结果，如无文字则为空字符串）",
                  "description": "对图片内容的详细描述",
                  "summary": "图片的简短摘要（100字以内）"
                }
                """;
        }
    }
}
