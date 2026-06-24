package com.epilogue.admin.modules.ai.dto;

import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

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
    private List<ToolCallTrace> toolCalls;
}
