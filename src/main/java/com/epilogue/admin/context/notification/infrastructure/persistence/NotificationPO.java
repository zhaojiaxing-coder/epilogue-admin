package com.epilogue.admin.context.notification.infrastructure.persistence;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_notification")
public class NotificationPO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String type;
    private String targetRole;
    private Long targetUser;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}
