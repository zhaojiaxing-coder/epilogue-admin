package com.epilogue.admin.shared.infrastructure.event.impl;

import com.epilogue.admin.shared.infrastructure.event.OutboxMessage;
import com.epilogue.admin.shared.infrastructure.event.OutboxRepository;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 发件箱 Relay Quartz Job — 定时轮询发件箱表，将 PENDING 事件投递
 *
 * @author epilogue
 */
@Component
public class OutboxRelayJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayJob.class);

    @Autowired
    private OutboxRepository outboxRepository;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Override
    public void execute(JobExecutionContext context) {
        List<OutboxMessage> pending = outboxRepository.findPending(100);
        if (pending.isEmpty()) {
            return;
        }
        log.info("[OUTBOX RELAY] 发现 {} 条待投递事件", pending.size());

        for (OutboxMessage msg : pending) {
            try {
                if (rabbitTemplate != null) {
                    rabbitTemplate.convertAndSend("epilogue.events", "", msg.getPayload());
                    log.info("[OUTBOX RELAY] RabbitMQ 投递成功: eventId={} type={}", msg.getEventId(), msg.getEventType());
                } else {
                    applicationEventPublisher.publishEvent(msg);
                    log.info("[OUTBOX RELAY] Spring 本地事件投递: eventId={} type={}", msg.getEventId(), msg.getEventType());
                }
                outboxRepository.markAsSent(msg.getEventId());
            } catch (Exception e) {
                log.error("[OUTBOX RELAY] 投递失败: eventId={} type={}", msg.getEventId(), msg.getEventType(), e);
                outboxRepository.markAsFailed(msg.getEventId(), e.getMessage());
            }
        }
    }
}
