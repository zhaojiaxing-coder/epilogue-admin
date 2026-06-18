package com.epilogue.admin.modules.ai.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 文件分析响应 VO
 *
 * @author epilogue
 */
@Data
@Builder
public class FileAnalysisResponseVo {

    private String fileName;
    private String fileType;
    private String ocrText;
    private String description;
    private String summary;
    private long analysisTimeMs;
}
