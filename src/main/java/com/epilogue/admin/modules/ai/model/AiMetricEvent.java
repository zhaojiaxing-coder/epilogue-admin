package com.epilogue.admin.modules.ai.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI 指标事件持久化模型。
 *
 * @author epilogue
 */
@Data
@TableName("ai_metric_event")
public class AiMetricEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String eventType;
    private String eventName;
    private String operator;
    private String status;
    private String level;
    private Long latencyMs;
    private String detailJson;
    private LocalDateTime createTime;
}
