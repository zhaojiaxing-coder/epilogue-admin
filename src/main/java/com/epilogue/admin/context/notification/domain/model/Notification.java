package com.epilogue.admin.context.notification.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class Notification implements Serializable {

    private Long id;
    private String title;
    private String content;
    private String type;
    private String targetRole;
    private Long targetUser;
    private Boolean isRead;
    private LocalDateTime readTime;
    private LocalDateTime createTime;

    public static Notification create(String title, String content, String type, String targetRole, Long targetUser) {
        Notification n = new Notification();
        n.title = title;
        n.content = content;
        n.type = type != null ? type : "INFO";
        n.targetRole = targetRole;
        n.targetUser = targetUser;
        n.isRead = false;
        n.createTime = LocalDateTime.now();
        return n;
    }

    public void markAsRead() {
        this.isRead = true;
        this.readTime = LocalDateTime.now();
    }
}
