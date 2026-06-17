package com.epilogue.admin.context.ai.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * AI 查询结果领域模型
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
}
