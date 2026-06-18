package com.epilogue.admin.modules.ai.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 查询历史模型
 *
 * @author epilogue
 */
@Data
@TableName("ai_query_history")
public class AiQueryHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String queryText;
    private String generatedSql;
    private String queryResult;
    private String chartType;
    private String cacheLevel;
    private LocalDateTime createTime;

    // Explicit getters for MyBatis-Plus lambda queries
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getQueryText() { return queryText; }
    public void setQueryText(String queryText) { this.queryText = queryText; }

    public String getGeneratedSql() { return generatedSql; }
    public void setGeneratedSql(String generatedSql) { this.generatedSql = generatedSql; }

    public String getQueryResult() { return queryResult; }
    public void setQueryResult(String queryResult) { this.queryResult = queryResult; }

    public String getChartType() { return chartType; }
    public void setChartType(String chartType) { this.chartType = chartType; }

    public String getCacheLevel() { return cacheLevel; }
    public void setCacheLevel(String cacheLevel) { this.cacheLevel = cacheLevel; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
