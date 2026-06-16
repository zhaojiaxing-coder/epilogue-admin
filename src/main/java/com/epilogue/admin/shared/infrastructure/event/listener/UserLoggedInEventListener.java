package com.epilogue.admin.shared.infrastructure.event.listener;

import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 用户登录事件监听器 — 异步处理，不阻塞主流程
 *
 * @author epilogue
 */
@Component
public class UserLoggedInEventListener {

    private static final Logger log = LoggerFactory.getLogger(UserLoggedInEventListener.class);

    @Async
    @EventListener
    public void handle(UserLoggedInEvent event) {
        log.info("[EVENT HANDLED] 用户登录: userId={}, username={}, ip={}, eventId={}",
                event.getUserId(), event.getUsername(), event.getIp(), event.getEventId());
        // 后续可扩展：写入登录日志、发送通知、更新最后登录时间等
    }
}
