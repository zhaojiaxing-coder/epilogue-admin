package com.epilogue.admin.shared.infrastructure.event.impl;

import com.epilogue.admin.shared.domain.DomainEvent;
import com.epilogue.admin.shared.infrastructure.event.DomainEventPublisher;
import com.epilogue.admin.shared.infrastructure.event.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 发件箱领域事件发布器 — 先写发件箱表（与业务在同一事务），再由 Relay 异步投递到 RocketMQ
 *
 * @author epilogue
 */
@Primary
@Component
public class OutboxDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxDomainEventPublisher.class);

    private final OutboxRepository outboxRepository;

    public OutboxDomainEventPublisher(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Override
    public void publish(List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        for (DomainEvent event : events) {
            log.info("[OUTBOX] 事件写入发件箱: type={} eventId={}", event.eventType(), event.getEventId());
        }
        outboxRepository.saveAll(events);
    }
}
