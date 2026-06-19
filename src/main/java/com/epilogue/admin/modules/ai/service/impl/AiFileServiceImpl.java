package com.epilogue.admin.modules.ai.service.impl;

import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.modules.ai.infrastructure.client.QwenVLClient;
import com.epilogue.admin.modules.ai.infrastructure.metrics.AiMetricsService;
import com.epilogue.admin.modules.ai.infrastructure.util.ImageCompressionUtil;
import com.epilogue.admin.modules.ai.mapper.AiFileAnalysisHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisHistory;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisResult;
import com.epilogue.admin.modules.ai.service.AiFileService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Set;

/**
 * AI 文件分析服务实现。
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
    private final AiMetricsService metricsService;
    private final AiFileAnalysisHistoryMapper historyMapper;

    public AiFileServiceImpl(QwenVLClient qwenVLClient, ObjectMapper objectMapper, AiMetricsService metricsService,
                             AiFileAnalysisHistoryMapper historyMapper) {
        this.qwenVLClient = qwenVLClient;
        this.objectMapper = objectMapper;
        this.metricsService = metricsService;
        this.historyMapper = historyMapper;
    }

    @Override
    public AiFileAnalysisResult analyze(MultipartFile file) {
        long startTime = System.currentTimeMillis();
        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        long fileSize = file.getSize();
        String fileHash = null;

        try {
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                throw new IllegalArgumentException("不支持的文件类型: " + contentType
                    + "，仅支持 PNG/JPG/GIF/WebP/PDF");
            }
            if (fileSize > MAX_FILE_SIZE) {
                throw new IllegalArgumentException("文件大小超过限制（最大 10MB）");
            }

            byte[] bytes = file.getBytes();
            fileHash = sha256(bytes);
            validateMagicBytes(bytes, contentType);

            byte[] modelBytes = bytes;
            if (contentType.startsWith("image/")) {
                modelBytes = ImageCompressionUtil.compress(bytes, contentType);
            }
            String base64Content = Base64.getEncoder().encodeToString(modelBytes);

            JsonNode response = qwenVLClient.analyzeFile(base64Content, contentType, fileName);
            String content = response.path("choices").get(0)
                    .path("message").path("content").asText("");

            ParsedFileAnalysis parsed = parseModelContent(content);
            AiFileAnalysisResult result = AiFileAnalysisResult.of(
                    fileName, contentType,
                    parsed.ocrText(), parsed.description(), parsed.summary(),
                    System.currentTimeMillis() - startTime);

            metricsService.recordIntent("FILE_ANALYSIS", 0.92);
            metricsService.recordToolCall("SUCCESS");
            metricsService.recordPipelineEvent("FILE_ANALYSIS 文件解析完成：" + fileName, "FILE_ANALYSIS_AGENT", true);
            saveHistory(fileName, contentType, fileSize, fileHash, result, "SUCCESS", null);
            return result;
        } catch (RuntimeException e) {
            saveHistory(fileName, contentType, fileSize, fileHash, null, "FAILURE", e.getMessage());
            metricsService.recordAiFailure("文件分析失败：" + e.getMessage());
            throw e;
        } catch (Exception e) {
            saveHistory(fileName, contentType, fileSize, fileHash, null, "FAILURE", e.getMessage());
            metricsService.recordAiFailure("文件分析失败：" + e.getMessage());
            throw new RuntimeException("文件读取失败", e);
        }
    }

    private ParsedFileAnalysis parseModelContent(String content) {
        try {
            String jsonStr = content.replaceAll("```json\\s*", "")
                    .replaceAll("```\\s*", "").trim();
            JsonNode resultJson = objectMapper.readTree(jsonStr);
            return new ParsedFileAnalysis(
                    resultJson.path("ocrText").asText(""),
                    resultJson.path("description").asText(""),
                    resultJson.path("summary").asText("")
            );
        } catch (Exception e) {
            String summary = content.length() > 200 ? content.substring(0, 200) + "..." : content;
            return new ParsedFileAnalysis("", content, summary);
        }
    }

    /**
     * 魔数校验：读取文件头字节验证真实类型，防止伪造 Content-Type。
     */
    void validateMagicBytes(byte[] bytes, String declaredType) {
        if (bytes == null || bytes.length < 4) {
            throw new IllegalArgumentException("文件内容异常，无法读取文件头");
        }
        String normalizedType = "image/jpg".equals(declaredType) ? "image/jpeg" : declaredType;
        boolean matched = switch (normalizedType) {
            case "image/png" -> startsWith(bytes, new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});
            case "image/jpeg" -> startsWith(bytes, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
            case "image/gif" -> startsWith(bytes, new byte[]{0x47, 0x49, 0x46, 0x38});
            case "image/webp" -> bytes.length >= 12
                    && startsWith(bytes, new byte[]{0x52, 0x49, 0x46, 0x46})
                    && bytes[8] == 0x57 && bytes[9] == 0x45 && bytes[10] == 0x42 && bytes[11] == 0x50;
            case "application/pdf" -> startsWith(bytes, new byte[]{0x25, 0x50, 0x44, 0x46});
            default -> false;
        };
        if (!matched) {
            throw new IllegalArgumentException("文件类型与扩展名不匹配，拒绝上传");
        }
    }

    private boolean startsWith(byte[] bytes, byte[] expected) {
        if (bytes.length < expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if (bytes[i] != expected[i]) {
                return false;
            }
        }
        return true;
    }

    private String sha256(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (Exception e) {
            log.warn("文件 SHA-256 计算失败: {}", e.getMessage());
            return null;
        }
    }

    private void saveHistory(String fileName, String fileType, long fileSize, String fileHash,
                             AiFileAnalysisResult result, String status, String errorMessage) {
        try {
            AiFileAnalysisHistory history = new AiFileAnalysisHistory();
            history.setUserId(SecurityUtils.getUserId());
            history.setFileName(fileName);
            history.setFileType(fileType);
            history.setFileSize(fileSize);
            history.setFileHash(fileHash);
            history.setOcrText(result == null ? null : result.getOcrText());
            history.setDescription(result == null ? null : result.getDescription());
            history.setSummary(result == null ? null : result.getSummary());
            history.setDurationMs(result == null ? null : result.getAnalysisTimeMs());
            history.setStatus(status);
            history.setErrorMessage(errorMessage);
            history.setCreateTime(LocalDateTime.now());
            historyMapper.insert(history);
        } catch (Exception e) {
            log.warn("保存 AI 文件分析历史失败: {}", e.getMessage());
        }
    }

    private record ParsedFileAnalysis(String ocrText, String description, String summary) {}
}
