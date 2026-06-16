package com.epilogue.admin.shared.infrastructure.event.impl;

import com.epilogue.admin.shared.infrastructure.event.OutboxMessage;
import com.epilogue.admin.shared.infrastructure.event.OutboxRepository;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 发件箱 Relay — 定时轮询发件箱表，将 PENDING 事件投递到 RocketMQ
 * <p>
 * 当 rocketmq.enabled=false 时，降级为 Spring 本地事件发布。
 *
 * @author epilogue
 */
@Component
public class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);

    private final OutboxRepository outboxRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final boolean rocketmqEnabled;

    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;

    public OutboxRelayScheduler(
            OutboxRepository outboxRepository,
            ApplicationEventPublisher applicationEventPublisher,
            @Value("${rocketmq.enabled:false}") boolean rocketmqEnabled) {
        this.outboxRepository = outboxRepository;
        this.applicationEventPublisher = applicationEventPublisher;
        this.rocketmqEnabled = rocketmqEnabled;
    }

    /**
     * 每 5 秒轮询一次发件箱，投递 PENDING 事件
     */
    @Scheduled(fixedDelay = 5000)
    public void relay() {
        List<OutboxMessage> pending = outboxRepository.findPending(100);
        if (pending.isEmpty()) {
            return;
        }
        log.info("[OUTBOX RELAY] 发现 {} 条待投递事件", pending.size());

        for (OutboxMessage msg : pending) {
            try {
                if (rocketmqEnabled && rocketMQTemplate != null) {
                    rocketMQTemplate.convertAndSend("epilogue-events", msg.getPayload());
                    log.info("[OUTBOX RELAY] RocketMQ 投递成功: eventId={} type={}", msg.getEventId(), msg.getEventType());
                } else {
                    // 降级：通过 Spring 本地事件通知监听器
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
