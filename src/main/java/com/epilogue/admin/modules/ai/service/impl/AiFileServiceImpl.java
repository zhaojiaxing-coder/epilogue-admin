package com.epilogue.admin.modules.ai.service.impl;

import com.epilogue.admin.modules.ai.infrastructure.client.QwenVLClient;
import com.epilogue.admin.modules.ai.infrastructure.util.ImageCompressionUtil;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisResult;
import com.epilogue.admin.modules.ai.service.AiFileService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

/**
 * AI 文件分析服务实现
 *
 * @author epilogue
 */
@Service
public class AiFileServiceImpl implements AiFileService {

    private static final Logger log = LoggerFactory.getLogger(AiFileServiceImpl.class);

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
        "image/png", "image/jpeg", "image/jpg", "image/gif", "image/webp",
        "application/pdf"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private final QwenVLClient qwenVLClient;
    private final ObjectMapper objectMapper;

    public AiFileServiceImpl(QwenVLClient qwenVLClient, ObjectMapper objectMapper) {
        this.qwenVLClient = qwenVLClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiFileAnalysisResult analyze(MultipartFile file) {
        long startTime = System.currentTimeMillis();

        // 校验文件类型（Content-Type 请求头）
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型: " + contentType
                + "，仅支持 PNG/JPG/GIF/WebP/PDF");
        }

        // 魔数校验：防止伪造 Content-Type 上传恶意文件
        validateMagicBytes(file, contentType);

        // 校验文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小超过限制（最大 10MB）");
        }

        // 读取文件并 Base64 编码（图片先压缩）
        String base64Content;
        try {
            byte[] bytes = file.getBytes();
            if (contentType != null && contentType.startsWith("image/")) {
                bytes = ImageCompressionUtil.compress(bytes, contentType);
            }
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

    /**
     * 魔数校验：读取文件头字节验证真实类型，防止伪造 Content-Type
     */
    private void validateMagicBytes(MultipartFile file, String declaredType) {
        Map<String, byte[]> magicBytes = Map.of(
            "image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47},
            "image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF},
            "image/gif", new byte[]{0x47, 0x49, 0x46, 0x38},
            "image/webp", new byte[]{0x52, 0x49, 0x46, 0x46},
            "application/pdf", new byte[]{0x25, 0x50, 0x44, 0x46}
        );

        byte[] expected = magicBytes.get(declaredType);
        if (expected == null) {
            return; // 未知类型跳过魔数校验
        }

        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[expected.length];
            int read = is.read(header);
            if (read < expected.length) {
                throw new IllegalArgumentException("文件内容异常，无法读取文件头");
            }
            for (int i = 0; i < expected.length; i++) {
                if (header[i] != expected[i]) {
                    throw new IllegalArgumentException("文件类型与扩展名不匹配，拒绝上传");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("文件读取失败", e);
        }
    }
}
