package com.epilogue.admin.modules.notification.service;

import com.epilogue.admin.modules.notification.model.Notification;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通知 SSE 连接管理服务。
 * <p>该类不直接暴露 HTTP 接口，只负责维护用户到 SseEmitter 的连接映射和消息推送。</p>
 *
 * @author epilogue
 */
@Service
public class NotificationSseService {

    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("SSE 订阅缺少用户上下文");
        }
        SseEmitter emitter = new SseEmitter(0L);
        // 同一用户新旧连接会互相顶替（刷新页面、多标签页都会重建连接）。
        // 回调必须按 key+value 删除：只按 userId 删会把刚刚注册的新连接一起清掉，
        // 表现为"刷新后通知再也收不到，直到再次刷新"。
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId, emitter));
        emitter.onTimeout(() -> emitters.remove(userId, emitter));
        emitter.onError(e -> emitters.remove(userId, emitter));

        try {
            emitter.send(SseEmitter.event().name("connected").data("OK"));
        } catch (IOException e) {
            emitters.remove(userId, emitter);
        }

        return emitter;
    }

    public void push(Notification notification) {
        Long targetUser = notification.getTargetUser();
        if (targetUser == null) {
            return;
        }
        SseEmitter emitter = emitters.get(targetUser);
        if (emitter == null) {
            return;
        }
        try {
            emitter.send(SseEmitter.event().name("notification").data(notification));
        } catch (IOException e) {
            emitters.remove(targetUser, emitter);
        }
    }
}
