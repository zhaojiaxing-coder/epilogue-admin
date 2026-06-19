package com.epilogue.admin.modules.ai.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI 查询历史模型
 *
 * @author epilogue
 */
@Data
@TableName("ai_query_history")
public class AiQueryHistory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String queryText;
    private String generatedSql;
    private String queryResult;
    private String chartType;
    private String cacheLevel;
    private String intentType;
    private String agentPlanJson;
    private String toolCallsJson;
    private String summary;
    private String insightsJson;
    private String suggestionsJson;
    private Double confidence;
    private Integer rowCount;
    private Long durationMs;
    private String status;
    private String errorMessage;
    private LocalDateTime createTime;

}
