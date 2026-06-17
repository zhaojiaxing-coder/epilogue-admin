package com.epilogue.admin.context.ai.infrastructure.persistence;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 查询历史持久化对象
 *
 * @author epilogue
 */
@Data
@TableName("ai_query_history")
public class AiQueryHistoryPO {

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
