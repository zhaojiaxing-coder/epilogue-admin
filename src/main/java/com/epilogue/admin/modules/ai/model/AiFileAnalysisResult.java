package com.epilogue.admin.modules.ai.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * AI 文件分析结果模型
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

    // Explicit getters/setters
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getOcrText() { return ocrText; }
    public void setOcrText(String ocrText) { this.ocrText = ocrText; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public long getAnalysisTimeMs() { return analysisTimeMs; }
    public void setAnalysisTimeMs(long analysisTimeMs) { this.analysisTimeMs = analysisTimeMs; }
}
