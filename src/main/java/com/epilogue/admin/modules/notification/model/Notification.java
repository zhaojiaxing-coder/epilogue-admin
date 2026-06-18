package com.epilogue.admin.modules.notification.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@TableName("sys_notification")
public class Notification implements Serializable {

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

    // Explicit getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public Long getTargetUser() { return targetUser; }
    public void setTargetUser(Long targetUser) { this.targetUser = targetUser; }

    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }

    public LocalDateTime getReadTime() { return readTime; }
    public void setReadTime(LocalDateTime readTime) { this.readTime = readTime; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
