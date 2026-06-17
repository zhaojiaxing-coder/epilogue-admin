package com.epilogue.admin.context.ai.interfaces.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * NL2SQL 查询响应 VO
 *
 * @author epilogue
 */
@Data
@Builder
public class Nl2SqlResponseVo {

    private String question;
    private String generatedSql;
    private List<Map<String, Object>> rows;
    private List<String> columns;
    private String chartType;
    private String cacheLevel;
    private long executionTimeMs;
}
