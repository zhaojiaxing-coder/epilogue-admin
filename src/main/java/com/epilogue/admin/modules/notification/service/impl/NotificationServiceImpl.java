package com.epilogue.admin.modules.notification.service.impl;

import com.epilogue.admin.modules.notification.service.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.notification.mapper.NotificationMapper;
import com.epilogue.admin.modules.notification.model.Notification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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
            .eq(Notification::getTargetUser, userId);
        return Math.toIntExact(notificationMapper.selectCount(w));
    }

    @Override
    @Transactional
    public void markAsRead(Long id, Long userId) {
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        LambdaUpdateWrapper<Notification> w = new LambdaUpdateWrapper<>();
        w.eq(Notification::getId, id);
        w.eq(Notification::getTargetUser, userId);
        Notification update = new Notification();
        update.setIsRead(1);
        // read_time 不写就永远为 null：列表里无法展示"何时已读"，也无法按已读时间清理。
        update.setReadTime(LocalDateTime.now());
        notificationMapper.update(update, w);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        LambdaQueryWrapper<Notification> w = new LambdaQueryWrapper<>();
        w.eq(Notification::getIsRead, 0)
            .eq(Notification::getTargetUser, userId);
        Notification update = new Notification();
        update.setIsRead(1);
        update.setReadTime(LocalDateTime.now());
        notificationMapper.update(update, w);
    }

    @Override
    @Transactional
    public void createAndPush(Notification notification) {
        notificationMapper.insert(notification);
        notificationSseService.push(notification);
    }
}
