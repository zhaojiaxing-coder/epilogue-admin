package com.epilogue.admin.modules.notification.controller;

import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.modules.notification.model.Notification;
import com.epilogue.admin.modules.notification.service.NotificationSseService;
import com.epilogue.admin.modules.notification.service.NotificationSseTicketService;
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
    private final NotificationSseTicketService notificationSseTicketService;

    public NotificationController(NotificationService notificationService,
                                  NotificationSseService notificationSseService,
                                  NotificationSseTicketService notificationSseTicketService) {
        this.notificationService = notificationService;
        this.notificationSseService = notificationSseService;
        this.notificationSseTicketService = notificationSseTicketService;
    }

    @Operation(summary = "签发通知 SSE 短期票据",
            description = "在正常登录鉴权下签发一次性短期票据，供 EventSource 建立连接时使用，避免登录 token 暴露到 URL")
    @PostMapping("/subscribe-ticket")
    public ApiResponse<Map<String, String>> subscribeTicket() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        String ticket = notificationSseTicketService.issue(userId);
        return ApiResponse.success(Map.of("ticket", ticket));
    }

    @Operation(summary = "SSE 订阅通知", description = "通过短期一次性票据订阅，URL 不携带登录 token")
    @GetMapping("/subscribe")
    public SseEmitter subscribe(@RequestParam String ticket) {
        Long userId = notificationSseTicketService.consume(ticket)
                .orElseThrow(() -> new ServiceException(ErrorCode.UNAUTHORIZED, "通知订阅票据无效或已过期"));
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
