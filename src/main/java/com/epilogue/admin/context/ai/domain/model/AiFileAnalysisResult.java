package com.epilogue.admin.context.ai.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * AI 文件分析结果领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class AiFileAnalysisResult implements Serializable {

    private String fileName;
    private String fileType;
    private String ocrText;
    private String description;
    private String summary;
    private long analysisTimeMs;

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
}
