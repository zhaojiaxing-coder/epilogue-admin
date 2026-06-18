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

}
