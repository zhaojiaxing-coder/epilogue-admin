package com.epilogue.admin.modules.ai.model;

import com.epilogue.admin.modules.ai.runtime.ToolCallTrace;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 文件分析结果模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class AiFileAnalysisResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String fileName;
    private String fileType;
    private String ocrText;
    private String description;
    private String summary;
    private long analysisTimeMs;
    private List<ToolCallTrace> toolCalls = new ArrayList<>();

    public AiFileAnalysisResult() {}

    public static AiFileAnalysisResult of(String fileName, String fileType,
                                           String ocrText, String description,
                                           String summary, long analysisTimeMs) {
        AiFileAnalysisResult result = new AiFileAnalysisResult();
        result.fileName = fileName;
        result.fileType = fileType;
        result.ocrText = ocrText;
        result.description = description;
        result.summary = summary;
        result.analysisTimeMs = analysisTimeMs;
        return result;
    }

    public void applyToolCalls(List<ToolCallTrace> toolCalls) {
        this.toolCalls = toolCalls == null ? new ArrayList<>() : toolCalls;
    }

}
