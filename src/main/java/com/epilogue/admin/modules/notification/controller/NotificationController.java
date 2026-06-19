package com.epilogue.admin.modules.notification.controller;

import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.notification.model.Notification;
import com.epilogue.admin.modules.notification.service.NotificationSseService;
import com.epilogue.admin.modules.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@SuppressWarnings("ALL")
@Tag(name = "通知管理", description = "通知列表与 SSE 订阅接口")
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationSseService notificationSseService;

    public NotificationController(NotificationService notificationService, NotificationSseService notificationSseService) {
        this.notificationService = notificationService;
        this.notificationSseService = notificationSseService;
    }

    @Operation(summary = "SSE 订阅通知")
    @GetMapping("/subscribe")
    public SseEmitter subscribe() {
        Long userId = SecurityUtils.getUserId();
        return notificationSseService.subscribe(userId);
    }

    @Operation(summary = "获取通知列表")
    @GetMapping("/list")
    public ApiResponse list() {
        Long userId = SecurityUtils.getUserId();
        List<Notification> list = notificationService.listByUser(userId);
        return ApiResponse.success(list);
    }

    @Operation(summary = "获取未读数量")
    @GetMapping("/unread-count")
    public ApiResponse unreadCount() {
        Long userId = SecurityUtils.getUserId();
        int count = notificationService.countUnread(userId);
        return ApiResponse.success(Map.of("count", count));
    }

    @Operation(summary = "标记已读")
    @PutMapping("/read/{id}")
    public ApiResponse markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        notificationService.markAsRead(id, userId);
        return ApiResponse.success();
    }

    @Operation(summary = "全部已读")
    @PutMapping("/read-all")
    public ApiResponse markAllAsRead() {
        Long userId = SecurityUtils.getUserId();
        notificationService.markAllAsRead(userId);
        return ApiResponse.success();
    }
}
