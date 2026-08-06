package com.epilogue.admin.modules.notification.service;

import com.epilogue.admin.modules.notification.service.impl.NotificationServiceImpl;

import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.modules.notification.mapper.NotificationMapper;
import com.epilogue.admin.modules.notification.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 通知服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private NotificationSseService notificationSseService;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private Notification sampleNotification;

    @BeforeEach
    void setUp() {
        sampleNotification = Notification.create("系统通知", "测试内容", "INFO", null, 1L);
        sampleNotification.setId(1L);
    }

    @Test
    @DisplayName("查询用户通知列表 - 包含全局通知")
    void listByUser() {
        when(notificationMapper.selectList(any())).thenReturn(Arrays.asList(sampleNotification));

        List<Notification> result = notificationService.listByUser(1L);

        assertEquals(1, result.size());
        assertEquals("系统通知", result.get(0).getTitle());
    }

    @Test
    @DisplayName("查询未读数量")
    void countUnread() {
        when(notificationMapper.selectCount(any())).thenReturn(5L);

        int count = notificationService.countUnread(1L);

        assertEquals(5, count);
    }

    @Test
    @DisplayName("标记已读 - 成功")
    void markAsRead_success() {
        when(notificationMapper.update(any(Notification.class), any())).thenReturn(1);

        assertDoesNotThrow(() -> notificationService.markAsRead(1L, 1L));
    }

    @Test
    @DisplayName("标记已读 - 用户ID为空抛出异常")
    void markAsRead_nullUserId() {
        assertThrows(ServiceException.class, () -> notificationService.markAsRead(1L, null));
    }

    @Test
    @DisplayName("全部已读 - 成功")
    void markAllAsRead_success() {
        when(notificationMapper.update(any(Notification.class), any())).thenReturn(3);

        assertDoesNotThrow(() -> notificationService.markAllAsRead(1L));
    }

    @Test
    @DisplayName("全部已读 - 用户ID为空抛出异常")
    void markAllAsRead_nullUserId() {
        assertThrows(ServiceException.class, () -> notificationService.markAllAsRead(null));
    }

    @Test
    @DisplayName("创建并推送通知")
    void createAndPush() {
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);
        doNothing().when(notificationSseService).push(any(Notification.class));

        notificationService.createAndPush(sampleNotification);

        verify(notificationMapper).insert(sampleNotification);
        verify(notificationSseService).push(sampleNotification);
    }
}
