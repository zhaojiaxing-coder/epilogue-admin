package com.epilogue.admin.shared.infrastructure.event.persistence;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("outbox_message")
public class OutboxMessagePO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String eventId;
    private String eventType;
    private String payload;
    private String status;
    private String errorMsg;
    private LocalDateTime createTime;
    private LocalDateTime sentTime;
}
