package com.epilogue.admin.context.notification.interfaces;

import com.epilogue.admin.context.notification.domain.model.Notification;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class SseController {

    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.put(userId, emitter);

        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(() -> emitters.remove(userId));
        emitter.onError(e -> emitters.remove(userId));

        // 发送连接成功事件
        try {
            emitter.send(SseEmitter.event().name("connected").data("OK"));
        } catch (IOException e) {
            emitters.remove(userId);
        }

        return emitter;
    }

    public void push(Notification notification) {
        Long targetUser = notification.getTargetUser();
        if (targetUser != null) {
            SseEmitter emitter = emitters.get(targetUser);
            if (emitter != null) {
                try {
                    emitter.send(SseEmitter.event().name("notification").data(notification));
                } catch (IOException e) {
                    emitters.remove(targetUser);
                }
            }
        }
    }
}
