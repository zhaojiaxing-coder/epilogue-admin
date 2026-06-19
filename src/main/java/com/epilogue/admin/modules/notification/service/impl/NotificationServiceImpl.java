package com.epilogue.admin.modules.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.epilogue.admin.modules.notification.mapper.NotificationMapper;
import com.epilogue.admin.modules.notification.model.Notification;
import com.epilogue.admin.modules.notification.service.NotificationSseService;
import com.epilogue.admin.modules.notification.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationSseService notificationSseService;

    public NotificationServiceImpl(NotificationMapper notificationMapper, NotificationSseService notificationSseService) {
        this.notificationMapper = notificationMapper;
        this.notificationSseService = notificationSseService;
    }

    @Override
    public List<Notification> listByUser(Long userId) {
        LambdaQueryWrapper<Notification> w = new LambdaQueryWrapper<>();
        w.eq(Notification::getTargetUser, userId)
            .or().isNull(Notification::getTargetUser)
            .orderByDesc(Notification::getCreateTime);
        return notificationMapper.selectList(w);
    }

    @Override
    public int countUnread(Long userId) {
        LambdaQueryWrapper<Notification> w = new LambdaQueryWrapper<>();
        w.eq(Notification::getIsRead, 0)
            .and(wr -> wr.eq(Notification::getTargetUser, userId).or().isNull(Notification::getTargetUser));
        return Math.toIntExact(notificationMapper.selectCount(w));
    }

    @Override
    @Transactional
    public void markAsRead(Long id) {
        LambdaUpdateWrapper<Notification> w = new LambdaUpdateWrapper<>();
        w.eq(Notification::getId, id);
        Notification update = new Notification();
        update.setIsRead(1);
        notificationMapper.update(update, w);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> w = new LambdaQueryWrapper<>();
        w.eq(Notification::getIsRead, 0)
            .and(wr -> wr.eq(Notification::getTargetUser, userId).or().isNull(Notification::getTargetUser));
        Notification update = new Notification();
        update.setIsRead(1);
        notificationMapper.update(update, w);
    }

    @Override
    @Transactional
    public void createAndPush(Notification notification) {
        notificationMapper.insert(notification);
        notificationSseService.push(notification);
    }
}
