package com.epilogue.admin.shared.infrastructure.event.listener;

import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 用户登录事件监听器 — RabbitMQ 异步消费
 *
 * @author epilogue
 */
@Component
@ConditionalOnBean(RabbitTemplate.class)
public class UserLoggedInEventListener {

    private static final Logger log = LoggerFactory.getLogger(UserLoggedInEventListener.class);

    @RabbitListener(queues = "auth.user.logged_in")
    public void handle(UserLoggedInEvent event) {
        log.info("[EVENT HANDLED] 用户登录: userId={}, username={}, ip={}",
                event.getUserId(), event.getUsername(), event.getIp());
    }
}
