package com.epilogue.admin.modules.notification.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("sys_notification")
public class Notification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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

    public static Notification create(String title, String content, String type, String targetRole, Long targetUser) {
        Notification n = new Notification();
        n.title = title;
        n.content = content;
        n.type = type != null ? type : "INFO";
        n.targetRole = targetRole;
        n.targetUser = targetUser;
        n.isRead = 0;
        n.createTime = LocalDateTime.now();
        return n;
    }

    public void markAsRead() {
        this.isRead = 1;
        this.readTime = LocalDateTime.now();
    }

}
