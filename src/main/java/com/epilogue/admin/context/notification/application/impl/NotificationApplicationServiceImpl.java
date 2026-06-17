package com.epilogue.admin.context.notification.application.impl;

import com.epilogue.admin.context.notification.application.NotificationApplicationService;
import com.epilogue.admin.context.notification.domain.model.Notification;
import com.epilogue.admin.context.notification.domain.repository.NotificationRepository;
import com.epilogue.admin.context.notification.interfaces.SseController;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationApplicationServiceImpl implements NotificationApplicationService {

    private final NotificationRepository notificationRepository;
    private final SseController sseController;

    public NotificationApplicationServiceImpl(NotificationRepository notificationRepository, SseController sseController) {
        this.notificationRepository = notificationRepository;
        this.sseController = sseController;
    }

    @Override
    public List<Notification> listByUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public int countUnread(Long userId) {
        return notificationRepository.countUnread(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        notificationRepository.markAsRead(id);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Override
    @Transactional
    public void createAndPush(Notification notification) {
        notificationRepository.save(notification);
        sseController.push(notification);
    }
}
