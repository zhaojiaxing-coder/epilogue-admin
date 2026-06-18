package com.epilogue.admin.shared.infrastructure.event.listener;

import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.constant.OperationStatus;
import com.epilogue.admin.modules.auth.event.UserLoggedInEvent;
import com.epilogue.admin.modules.system.log.model.OperationLog;
import com.epilogue.admin.modules.system.log.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@Component
@ConditionalOnBean(RabbitTemplate.class)
@RequiredArgsConstructor
public class UserLoggedInEventListener {

    private static final Logger log = LoggerFactory.getLogger(UserLoggedInEventListener.class);

    private final OperationLogMapper operationLogMapper;

    @RabbitListener(queues = "auth.user.logged_in")
    public void handle(UserLoggedInEvent event) {
        log.info("[EVENT HANDLED] 用户登录: userId={}, username={}, ip={}",
                event.getUserId(), event.getUsername(), event.getIp());

        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setTitle(Messages.LOGIN_SUCCESS);
            operationLog.setBusinessType(BusinessType.LOGIN.name());
            operationLog.setMethod("AuthServiceImpl.login");
            operationLog.setRequestMethod("POST");
            operationLog.setRequestUri("/api/login");
            operationLog.setOperatorName(event.getUsername());
            operationLog.setOperatorIp(event.getIp());
            operationLog.setParams("{\"username\": \"" + event.getUsername() + "\"}");
            operationLog.setResult(Messages.LOGIN_SUCCESS);
            operationLog.setStatus(OperationStatus.SUCCESS);
            operationLog.setCostTime(0L);
            operationLog.setCreateTime(LocalDateTime.now());

            operationLogMapper.insert(operationLog);
            log.info("登录事件已记录到操作日志: userId={}, username={}", event.getUserId(), event.getUsername());
        } catch (Exception e) {
            log.error("处理登录事件失败: userId={}", event.getUserId(), e);
        }
    }
}
