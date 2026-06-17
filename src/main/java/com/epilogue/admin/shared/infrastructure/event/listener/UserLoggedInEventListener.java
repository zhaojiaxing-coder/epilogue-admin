package com.epilogue.admin.shared.infrastructure.event.listener;

import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import com.epilogue.admin.context.system.infrastructure.persistence.OperationLogPO;
import com.epilogue.admin.context.system.infrastructure.persistence.mapper.OperationLogPOMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 用户登录事件监听器 — RabbitMQ 异步消费，写入操作日志
 *
 * @author epilogue
 */
@Slf4j
@Component
@ConditionalOnBean(RabbitTemplate.class)
@RequiredArgsConstructor
public class UserLoggedInEventListener {

    private final OperationLogPOMapper operationLogPOMapper;

    @RabbitListener(queues = "auth.user.logged_in")
    public void handle(UserLoggedInEvent event) {
        log.info("[EVENT HANDLED] 用户登录: userId={}, username={}, ip={}",
                event.getUserId(), event.getUsername(), event.getIp());

        try {
            OperationLogPO logPO = new OperationLogPO();
            logPO.setTitle("用户登录");
            logPO.setBusinessType("登录");
            logPO.setMethod("AuthApplicationServiceImpl.login");
            logPO.setRequestMethod("POST");
            logPO.setRequestUri("/api/login");
            logPO.setOperatorName(event.getUsername());
            logPO.setOperatorIp(event.getIp());
            logPO.setParams("{\"username\": \"" + event.getUsername() + "\"}");
            logPO.setResult("登录成功");
            logPO.setStatus("0");
            logPO.setCostTime(0L);
            logPO.setCreateTime(LocalDateTime.now());

            operationLogPOMapper.insert(logPO);
            log.info("登录事件已记录到操作日志: userId={}, username={}", event.getUserId(), event.getUsername());
        } catch (Exception e) {
            log.error("处理登录事件失败: userId={}", event.getUserId(), e);
        }
    }
}
