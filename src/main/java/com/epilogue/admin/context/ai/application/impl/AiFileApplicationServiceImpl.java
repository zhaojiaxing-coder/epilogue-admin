package com.epilogue.admin.context.ai.application.impl;

import com.epilogue.admin.context.ai.application.AiFileApplicationService;
import com.epilogue.admin.context.ai.domain.model.AiFileAnalysisResult;
import com.epilogue.admin.context.ai.infrastructure.client.QwenVLClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Set;

/**
 * AI 文件分析应用服务实现
 *
 * @author epilogue
 */
@Slf4j
@Service
public class AiFileApplicationServiceImpl implements AiFileApplicationService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
        "image/png", "image/jpeg", "image/jpg", "image/gif", "image/webp",
        "application/pdf"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final QwenVLClient qwenVLClient;
    private final ObjectMapper objectMapper;

    public AiFileApplicationServiceImpl(QwenVLClient qwenVLClient, ObjectMapper objectMapper) {
        this.qwenVLClient = qwenVLClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiFileAnalysisResult analyze(MultipartFile file) {
        long startTime = System.currentTimeMillis();

        // 校验文件类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型: " + contentType
                + "，仅支持 PNG/JPG/GIF/WebP/PDF");
        }

        // 校验文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小超过限制（最大 10MB）");
        }

        // 读取文件并 Base64 编码
        String base64Content;
        try {
            byte[] bytes = file.getBytes();
            base64Content = Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException("文件读取失败", e);
        }

        // 调用 Qwen-VL 分析
        JsonNode response = qwenVLClient.analyzeFile(base64Content, contentType,
                file.getOriginalFilename());

        // 解析响应
        String content = response.path("choices").get(0)
                .path("message").path("content").asText("");

        // 尝试解析 JSON 响应
        String ocrText = "";
        String description = "";
        String summary = "";
        try {
            String jsonStr = content.replaceAll("```json\\s*", "")
                                    .replaceAll("```\\s*", "").trim();
            JsonNode resultJson = objectMapper.readTree(jsonStr);
            ocrText = resultJson.path("ocrText").asText("");
            description = resultJson.path("description").asText("");
            summary = resultJson.path("summary").asText("");
        } catch (Exception e) {
            description = content;
            summary = content.length() > 200 ? content.substring(0, 200) + "..." : content;
        }

        return AiFileAnalysisResult.of(
                file.getOriginalFilename(), contentType,
                ocrText, description, summary,
                System.currentTimeMillis() - startTime);
    }
}
