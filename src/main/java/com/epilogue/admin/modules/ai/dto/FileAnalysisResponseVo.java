package com.epilogue.admin.modules.ai.dto;

/**
 * 文件分析响应 VO
 *
 * @author epilogue
 */
public class FileAnalysisResponseVo {

    private String fileName;
    private String fileType;
    private String ocrText;
    private String description;
    private String summary;
    private long analysisTimeMs;

    // Explicit builder
    public static FileAnalysisResponseVoBuilder builder() {
        return new FileAnalysisResponseVoBuilder();
    }

    public static class FileAnalysisResponseVoBuilder {
        private String fileName;
        private String fileType;
        private String ocrText;
        private String description;
        private String summary;
        private long analysisTimeMs;

        public FileAnalysisResponseVoBuilder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public FileAnalysisResponseVoBuilder fileType(String fileType) {
            this.fileType = fileType;
            return this;
        }

        public FileAnalysisResponseVoBuilder ocrText(String ocrText) {
            this.ocrText = ocrText;
            return this;
        }

        public FileAnalysisResponseVoBuilder description(String description) {
            this.description = description;
            return this;
        }

        public FileAnalysisResponseVoBuilder summary(String summary) {
            this.summary = summary;
            return this;
        }

        public FileAnalysisResponseVoBuilder analysisTimeMs(long analysisTimeMs) {
            this.analysisTimeMs = analysisTimeMs;
            return this;
        }

        public FileAnalysisResponseVo build() {
            FileAnalysisResponseVo vo = new FileAnalysisResponseVo();
            vo.fileName = this.fileName;
            vo.fileType = this.fileType;
            vo.ocrText = this.ocrText;
            vo.description = this.description;
            vo.summary = this.summary;
            vo.analysisTimeMs = this.analysisTimeMs;
            return vo;
        }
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
