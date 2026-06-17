package com.epilogue.admin.context.notification.domain.repository;

import com.epilogue.admin.context.notification.domain.model.Notification;

import java.util.List;

public interface NotificationRepository {

    void save(Notification notification);

    List<Notification> findByUserId(Long userId);

    int countUnread(Long userId);

    void markAsRead(Long id);

    void markAllAsRead(Long userId);
}
