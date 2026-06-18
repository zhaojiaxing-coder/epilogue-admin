package com.epilogue.admin.modules.ai.dto;

import java.util.List;
import java.util.Map;

/**
 * NL2SQL 查询响应 VO
 *
 * @author epilogue
 */
public class Nl2SqlResponseVo {

    private String question;
    private String generatedSql;
    private List<Map<String, Object>> rows;
    private List<String> columns;
    private String chartType;
    private String cacheLevel;
    private long executionTimeMs;

    // Explicit builder
    public static Nl2SqlResponseVoBuilder builder() {
        return new Nl2SqlResponseVoBuilder();
    }

    public static class Nl2SqlResponseVoBuilder {
        private String question;
        private String generatedSql;
        private List<Map<String, Object>> rows;
        private List<String> columns;
        private String chartType;
        private String cacheLevel;
        private long executionTimeMs;

        public Nl2SqlResponseVoBuilder question(String question) {
            this.question = question;
            return this;
        }

        public Nl2SqlResponseVoBuilder generatedSql(String generatedSql) {
            this.generatedSql = generatedSql;
            return this;
        }

        public Nl2SqlResponseVoBuilder rows(List<Map<String, Object>> rows) {
            this.rows = rows;
            return this;
        }

        public Nl2SqlResponseVoBuilder columns(List<String> columns) {
            this.columns = columns;
            return this;
        }

        public Nl2SqlResponseVoBuilder chartType(String chartType) {
            this.chartType = chartType;
            return this;
        }

        public Nl2SqlResponseVoBuilder cacheLevel(String cacheLevel) {
            this.cacheLevel = cacheLevel;
            return this;
        }

        public Nl2SqlResponseVoBuilder executionTimeMs(long executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
            return this;
        }

        public Nl2SqlResponseVo build() {
            Nl2SqlResponseVo vo = new Nl2SqlResponseVo();
            vo.question = this.question;
            vo.generatedSql = this.generatedSql;
            vo.rows = this.rows;
            vo.columns = this.columns;
            vo.chartType = this.chartType;
            vo.cacheLevel = this.cacheLevel;
            vo.executionTimeMs = this.executionTimeMs;
            return vo;
        }
    }

    // Explicit getters/setters
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getGeneratedSql() { return generatedSql; }
    public void setGeneratedSql(String generatedSql) { this.generatedSql = generatedSql; }

    public List<Map<String, Object>> getRows() { return rows; }
    public void setRows(List<Map<String, Object>> rows) { this.rows = rows; }

    public List<String> getColumns() { return columns; }
    public void setColumns(List<String> columns) { this.columns = columns; }

    public String getChartType() { return chartType; }
    public void setChartType(String chartType) { this.chartType = chartType; }

    public String getCacheLevel() { return cacheLevel; }
    public void setCacheLevel(String cacheLevel) { this.cacheLevel = cacheLevel; }

    public long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
}
