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
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Qwen-VL-Max API 客户端 — 负责多模态文件理解
 *
 * @author epilogue
 */
@Component
public class QwenVLClient {

    private static final Logger log = LoggerFactory.getLogger(QwenVLClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final AiMetricsService metricsService;

    public QwenVLClient(@Value("${ai.qwen-vl.base-url}") String baseUrl,
                        @Value("${ai.qwen-vl.api-key}") String apiKey,
                        @Value("${ai.qwen-vl.model}") String model,
                        @Value("${ai.qwen-vl.timeout:120s}") Duration timeout,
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
     * 分析文件（图片 OCR + 描述，PDF 摘要），含重试
     * @param base64Content 文件 Base64 编码内容
     * @param mimeType 文件 MIME 类型
     * @param fileName 文件名
     * @return 分析结果 JSON
     */
    public JsonNode analyzeFile(String base64Content, String mimeType, String fileName) {
        long startTime = System.currentTimeMillis();
        int maxAttempts = 2;
        Exception lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                JsonNode result = doAnalyzeFile(base64Content, mimeType, fileName);
                metricsService.recordLlmCall(model, true, System.currentTimeMillis() - startTime);
                return result;
            } catch (ServiceException e) {
                metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
                throw e; // 业务异常不重试
            } catch (Exception e) {
                lastException = e;
                if (attempt < maxAttempts) {
                    log.warn("Qwen-VL API 调用失败，第{}次重试: {}", attempt, e.getMessage());
                }
            }
        }
        metricsService.recordLlmCall(model, false, System.currentTimeMillis() - startTime);
        log.error("Qwen-VL API 调用失败，已重试{}次", maxAttempts, lastException);
        throw new ServiceException(ErrorCode.AI_FILE_ANALYSIS_FAILED,
                "AI 文件分析服务暂时不可用，已重试" + maxAttempts + "次");
    }

    private JsonNode doAnalyzeFile(String base64Content, String mimeType, String fileName) {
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

        String response = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readTree(response);
        } catch (Exception e) {
            log.error("Qwen-VL 响应解析失败: {}", response);
            throw new ServiceException(ErrorCode.AI_FILE_ANALYSIS_FAILED, "AI 返回了无法解析的响应");
        }
    }

    private String buildPrompt(String fileName, String mimeType) {
        if (mimeType != null && mimeType.equals("application/pdf")) {
            return """
                请分析这份 PDF 文档（只分析文档的前3页内容），并按以下 JSON 格式返回结果（只返回 JSON，不要其他内容）：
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
