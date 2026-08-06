package com.epilogue.admin.modules.ai.service.impl;

import com.epilogue.admin.modules.ai.service.*;

import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.ai.constant.AiHistoryStatus;
import com.epilogue.admin.modules.ai.provider.ImageCompressionUtil;
import com.epilogue.admin.modules.ai.provider.QwenVlProvider;
import com.epilogue.admin.modules.ai.runtime.AiMetricsService;
import com.epilogue.admin.modules.ai.mapper.AiFileAnalysisHistoryMapper;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisHistory;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisResult;
import com.epilogue.admin.modules.ai.service.AiFileService;
import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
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

    /** AI 文件分析单文件上限：10MB，避免大文件撑爆内存和模型上下文。 */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    /** 模型返回非 JSON 时，降级摘要最多截取 200 个字符。 */
    private static final int FALLBACK_SUMMARY_MAX_LENGTH = 200;
    /** 魔数校验至少需要读取 4 个文件头字节。 */
    private static final int MIN_MAGIC_BYTES_LENGTH = 4;
    /** WebP 文件头需要检查 RIFF 前缀和 WEBP 标识，因此至少需要 12 字节。 */
    private static final int WEBP_MAGIC_MIN_LENGTH = 12;
    /** WebP 标识在 RIFF 头中的起始偏移。 */
    private static final int WEBP_MARKER_OFFSET = 8;

    private final QwenVlProvider qwenVlProvider;
    private final ObjectMapper objectMapper;
    private final AiMetricsService metricsService;
    private final AiFileAnalysisHistoryMapper historyMapper;

    public AiFileServiceImpl(QwenVlProvider qwenVlProvider, ObjectMapper objectMapper, AiMetricsService metricsService,
                             AiFileAnalysisHistoryMapper historyMapper) {
        this.qwenVlProvider = qwenVlProvider;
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
        List<ToolCallTrace> toolCalls = new ArrayList<>();

        try {
            long toolStart = System.currentTimeMillis();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                throw new IllegalArgumentException("不支持的文件类型: " + contentType
                    + "，仅支持 PNG/JPG/GIF/WebP/PDF");
            }
            if (fileSize > MAX_FILE_SIZE) {
                throw new IllegalArgumentException("文件大小超过限制（最大 10MB）");
            }
            toolCalls.add(ToolCallTrace.success(
                    "validate_file_metadata",
                    "文件元数据校验",
                    "文件类型和大小校验通过",
                    System.currentTimeMillis() - toolStart,
                    Map.of(
                            "fileName", safeValue(fileName),
                            "fileType", safeValue(contentType),
                            "fileSize", fileSize
                    )
            ));

            toolStart = System.currentTimeMillis();
            byte[] bytes = file.getBytes();
            fileHash = sha256(bytes);
            validateMagicBytes(bytes, contentType);
            toolCalls.add(ToolCallTrace.success(
                    "verify_file_content",
                    "文件内容安全校验",
                    "已完成 SHA-256 摘要和文件头魔数校验",
                    System.currentTimeMillis() - toolStart,
                    Map.of("sha256", fileHash)
            ));

            toolStart = System.currentTimeMillis();
            byte[] modelBytes = bytes;
            if (contentType.startsWith("image/")) {
                modelBytes = ImageCompressionUtil.compress(bytes, contentType);
            }
            String base64Content = Base64.getEncoder().encodeToString(modelBytes);
            toolCalls.add(ToolCallTrace.success(
                    "prepare_model_input",
                    "模型输入预处理",
                    contentType.startsWith("image/") ? "图片已压缩并编码为 Base64" : "文件已编码为 Base64",
                    System.currentTimeMillis() - toolStart,
                    Map.of(
                            "originalBytes", bytes.length,
                            "modelBytes", modelBytes.length
                    )
            ));

            toolStart = System.currentTimeMillis();
            JsonNode response = qwenVlProvider.analyzeFile(base64Content, contentType, fileName);
            String content = response.path("choices").get(0)
                    .path("message").path("content").asText("");
            toolCalls.add(ToolCallTrace.success(
                    "analyze_multimodal_content",
                    "多模态模型分析",
                    "模型已返回 OCR、描述和摘要候选结果",
                    System.currentTimeMillis() - toolStart,
                    Map.of("responseChars", content.length())
            ));

            toolStart = System.currentTimeMillis();
            ParsedFileAnalysis parsed = parseModelContent(content);
            AiFileAnalysisResult result = AiFileAnalysisResult.of(
                    fileName, contentType,
                    parsed.ocrText(), parsed.description(), parsed.summary(),
                    System.currentTimeMillis() - startTime);
            toolCalls.add(ToolCallTrace.success(
                    "parse_file_insight",
                    "结构化结果解析",
                    "已解析为 OCR 文本、内容描述和摘要",
                    System.currentTimeMillis() - toolStart,
                    Map.of(
                            "ocrChars", parsed.ocrText() == null ? 0 : parsed.ocrText().length(),
                            "summaryChars", parsed.summary() == null ? 0 : parsed.summary().length()
                    )
            ));
            result.applyToolCalls(toolCalls);

            metricsService.recordIntent("FILE_ANALYSIS", 0.92);
            metricsService.recordToolCalls(toolCalls);
            metricsService.recordPipelineEvent("FILE_ANALYSIS 文件解析完成：" + fileName, "FILE_ANALYSIS_AGENT", true);
            saveHistory(fileName, contentType, fileSize, fileHash, result, AiHistoryStatus.SUCCESS.code(), null);
            return result;
        } catch (RuntimeException e) {
            recordFailureToolCall(toolCalls, startTime, fileName, contentType, e.getMessage());
            saveHistory(fileName, contentType, fileSize, fileHash, null, AiHistoryStatus.FAILURE.code(), e.getMessage());
            metricsService.recordAiFailure("文件分析失败：" + e.getMessage());
            metricsService.recordToolCalls(toolCalls);
            throw e;
        } catch (Exception e) {
            recordFailureToolCall(toolCalls, startTime, fileName, contentType, e.getMessage());
            saveHistory(fileName, contentType, fileSize, fileHash, null, AiHistoryStatus.FAILURE.code(), e.getMessage());
            metricsService.recordAiFailure("文件分析失败：" + e.getMessage());
            metricsService.recordToolCalls(toolCalls);
            throw new RuntimeException("文件读取失败", e);
        }
    }

    private void recordFailureToolCall(List<ToolCallTrace> toolCalls, long startTime,
                                       String fileName, String contentType, String reason) {
        toolCalls.add(ToolCallTrace.failure(
                "file_analysis_pipeline",
                "文件分析链路",
                "文件分析失败：" + reason,
                System.currentTimeMillis() - startTime,
                Map.of(
                        "fileName", safeValue(fileName),
                        "fileType", safeValue(contentType)
                )
        ));
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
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
            String summary = content.length() > FALLBACK_SUMMARY_MAX_LENGTH
                    ? content.substring(0, FALLBACK_SUMMARY_MAX_LENGTH) + "..."
                    : content;
            return new ParsedFileAnalysis("", content, summary);
        }
    }

    /**
     * 魔数校验：读取文件头字节验证真实类型，防止伪造 Content-Type。
     */
    public void validateMagicBytes(byte[] bytes, String declaredType) {
        if (bytes == null || bytes.length < MIN_MAGIC_BYTES_LENGTH) {
            throw new IllegalArgumentException("文件内容异常，无法读取文件头");
        }
        String normalizedType = "image/jpg".equals(declaredType) ? "image/jpeg" : declaredType;
        boolean matched = switch (normalizedType) {
            case "image/png" -> startsWith(bytes, new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47});
            case "image/jpeg" -> startsWith(bytes, new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
            case "image/gif" -> startsWith(bytes, new byte[]{0x47, 0x49, 0x46, 0x38});
            case "image/webp" -> bytes.length >= WEBP_MAGIC_MIN_LENGTH
                    && startsWith(bytes, new byte[]{0x52, 0x49, 0x46, 0x46})
                    && bytes[WEBP_MARKER_OFFSET] == 0x57
                    && bytes[WEBP_MARKER_OFFSET + 1] == 0x45
                    && bytes[WEBP_MARKER_OFFSET + 2] == 0x42
                    && bytes[WEBP_MARKER_OFFSET + 3] == 0x50;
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
