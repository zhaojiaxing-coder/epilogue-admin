package com.epilogue.admin.modules.notification.service;

import com.epilogue.admin.modules.notification.model.Notification;

import java.util.List;

public interface NotificationService {

    List<Notification> listByUser(Long userId);

    int countUnread(Long userId);

    void markAsRead(Long id, Long userId);

    void markAllAsRead(Long userId);

    void createAndPush(Notification notification);
}
