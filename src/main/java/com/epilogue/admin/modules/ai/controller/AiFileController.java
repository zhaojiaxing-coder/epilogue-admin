package com.epilogue.admin.modules.ai.controller;

import com.epilogue.admin.common.log.OperationLog;
import com.epilogue.admin.common.log.BusinessType;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.ai.dto.FileAnalysisResponse;
import com.epilogue.admin.modules.ai.runtime.RateLimiter;
import com.epilogue.admin.modules.ai.model.AiFileAnalysisResult;
import com.epilogue.admin.modules.ai.service.AiFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI 文件分析控制器
 *
 * @author epilogue
 */
@Tag(name = "AI 文件分析", description = "多模态文件理解接口（OCR/描述/摘要）")
@RestController
@RequestMapping("/api/ai")
public class AiFileController {

    private final AiFileService aiFileService;
    private final RateLimiter rateLimiter;

    public AiFileController(AiFileService aiFileService,
                            RateLimiter rateLimiter) {
        this.aiFileService = aiFileService;
        this.rateLimiter = rateLimiter;
    }

    @Operation(summary = "分析文件", description = "上传图片或 PDF，AI 自动进行 OCR 识别、内容描述和摘要生成")
    @OperationLog(title = "AI 文件分析", businessType = BusinessType.UPLOAD)
    @PostMapping("/file/analyze")
    public ApiResponse analyze(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ServiceException(Messages.FILE_EMPTY);
        }
        // 频率限制
        Long userId = SecurityUtils.getUserId();
        if (userId != null && !rateLimiter.tryAcquire(userId.toString())) {
            throw new ServiceException(ErrorCode.AI_RATE_LIMITED);
        }
        try {
            AiFileAnalysisResult result = aiFileService.analyze(file);
            return ApiResponse.success(toResponse(result));
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    private FileAnalysisResponse toResponse(AiFileAnalysisResult result) {
        return FileAnalysisResponse.builder()
                .fileName(result.getFileName())
                .fileType(result.getFileType())
                .ocrText(result.getOcrText())
                .description(result.getDescription())
                .summary(result.getSummary())
                .analysisTimeMs(result.getAnalysisTimeMs())
                .toolCalls(result.getToolCalls())
                .build();
    }
}
