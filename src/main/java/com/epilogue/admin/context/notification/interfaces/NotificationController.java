package com.epilogue.admin.context.notification.interfaces;

import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.notification.application.NotificationApplicationService;
import com.epilogue.admin.context.notification.domain.model.Notification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@Tag(name = "通知管理", description = "通知列表与 SSE 订阅接口")
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    private final NotificationApplicationService notificationApplicationService;
    private final SseController sseController;

    public NotificationController(NotificationApplicationService notificationApplicationService, SseController sseController) {
        this.notificationApplicationService = notificationApplicationService;
        this.sseController = sseController;
    }

    @Operation(summary = "SSE 订阅通知")
    @GetMapping("/subscribe")
    public SseEmitter subscribe() {
        Long userId = SecurityUtils.getUserId();
        return sseController.subscribe(userId);
    }

    @Operation(summary = "获取通知列表")
    @GetMapping("/list")
    public ApiResponse list() {
        Long userId = SecurityUtils.getUserId();
        List<Notification> list = notificationApplicationService.listByUser(userId);
        return ApiResponse.success(list);
    }

    @Operation(summary = "获取未读数量")
    @GetMapping("/unread-count")
    public ApiResponse unreadCount() {
        Long userId = SecurityUtils.getUserId();
        int count = notificationApplicationService.countUnread(userId);
        return ApiResponse.success(Map.of("count", count));
    }

    @Operation(summary = "标记已读")
    @PutMapping("/read/{id}")
    public ApiResponse markAsRead(@PathVariable Long id) {
        notificationApplicationService.markAsRead(id);
        return ApiResponse.success();
    }

    @Operation(summary = "全部已读")
    @PutMapping("/read-all")
    public ApiResponse markAllAsRead() {
        Long userId = SecurityUtils.getUserId();
        notificationApplicationService.markAllAsRead(userId);
        return ApiResponse.success();
    }
}
