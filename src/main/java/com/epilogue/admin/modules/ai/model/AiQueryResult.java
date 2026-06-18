package com.epilogue.admin.modules.ai.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * AI 查询结果模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class AiQueryResult implements Serializable {

    private String question;
    private String generatedSql;
    private List<Map<String, Object>> rows;
    private List<String> columns;
    private String chartType;
    private String cacheLevel;
    private long executionTimeMs;

    public AiQueryResult() {}

    public static AiQueryResult of(String question, String generatedSql,
                                    List<Map<String, Object>> rows, List<String> columns,
                                    String chartType, String cacheLevel, long executionTimeMs) {
        AiQueryResult result = new AiQueryResult();
        result.question = question;
        result.generatedSql = generatedSql;
        result.rows = rows;
        result.columns = columns;
        result.chartType = chartType;
        result.cacheLevel = cacheLevel;
        result.executionTimeMs = executionTimeMs;
        return result;
    }

    // Explicit getters and setters (fallback for Lombok issues)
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
