package com.epilogue.admin.shared.infrastructure.event.listener;

import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 用户登录事件监听器 — RabbitMQ 异步消费
 *
 * @author epilogue
 */
@Slf4j
@Component
@ConditionalOnBean(RabbitTemplate.class)
public class UserLoggedInEventListener {

    @RabbitListener(queues = "auth.user.logged_in")
    public void handle(UserLoggedInEvent event) {
        log.info("[EVENT HANDLED] 用户登录: userId={}, username={}, ip={}",
                event.getUserId(), event.getUsername(), event.getIp());
    }
}
