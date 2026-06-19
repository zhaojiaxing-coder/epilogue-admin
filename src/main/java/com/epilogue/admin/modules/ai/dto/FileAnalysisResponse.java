package com.epilogue.admin.modules.ai.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 文件分析响应。
 *
 * @author epilogue
 */
@Data
@Builder
public class FileAnalysisResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String fileName;
    private String fileType;
    private String ocrText;
    private String description;
    private String summary;
    private long analysisTimeMs;
}
