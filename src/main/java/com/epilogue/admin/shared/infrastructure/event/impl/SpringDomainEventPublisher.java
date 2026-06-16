package com.epilogue.admin.shared.infrastructure.event.impl;

import com.epilogue.admin.shared.domain.DomainEvent;
import com.epilogue.admin.shared.infrastructure.event.DomainEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Spring 领域事件发布器 — 基于 ApplicationEventPublisher + @EventListener
 *
 * @author epilogue
 */
@Component
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(SpringDomainEventPublisher.class);

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringDomainEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            log.info("[DOMAIN EVENT] type={} eventId={}", event.eventType(), event.getEventId());
            applicationEventPublisher.publishEvent(event);
        }
    }
}
