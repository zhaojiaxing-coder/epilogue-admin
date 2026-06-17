package com.epilogue.admin.context.notification.application;

import com.epilogue.admin.context.notification.domain.model.Notification;

import java.util.List;

public interface NotificationApplicationService {

    List<Notification> listByUser(Long userId);

    int countUnread(Long userId);

    void markAsRead(Long id);

    void markAllAsRead(Long userId);

    void createAndPush(Notification notification);
}
