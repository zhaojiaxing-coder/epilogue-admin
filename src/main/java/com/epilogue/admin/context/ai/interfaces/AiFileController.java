package com.epilogue.admin.context.ai.interfaces;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.context.ai.application.AiFileApplicationService;
import com.epilogue.admin.context.ai.domain.model.AiFileAnalysisResult;
import com.epilogue.admin.context.ai.interfaces.dto.FileAnalysisResponseVo;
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

    private final AiFileApplicationService aiFileApplicationService;

    public AiFileController(AiFileApplicationService aiFileApplicationService) {
        this.aiFileApplicationService = aiFileApplicationService;
    }

    @Operation(summary = "分析文件", description = "上传图片或 PDF，AI 自动进行 OCR 识别、内容描述和摘要生成")
    @OperationLog(title = "AI 文件分析", businessType = "UPLOAD")
    @PostMapping("/file/analyze")
    public AjaxResult analyze(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return AjaxResult.error("上传文件不能为空");
        }
        try {
            AiFileAnalysisResult result = aiFileApplicationService.analyze(file);
            return AjaxResult.success(toVo(result));
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("AI 文件分析失败: " + e.getMessage());
        }
    }

    private FileAnalysisResponseVo toVo(AiFileAnalysisResult result) {
        return FileAnalysisResponseVo.builder()
                .fileName(result.getFileName())
                .fileType(result.getFileType())
                .ocrText(result.getOcrText())
                .description(result.getDescription())
                .summary(result.getSummary())
                .analysisTimeMs(result.getAnalysisTimeMs())
                .build();
    }
}
