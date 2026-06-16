package com.epilogue.admin.shared.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 领域事件基类 — 所有跨上下文事件的父类
 *
 * @author epilogue
 */
public abstract class DomainEvent implements Serializable {

    private final String eventId;
    private final LocalDateTime occurredAt;

    protected DomainEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredAt = LocalDateTime.now();
    }

    public String getEventId() {
        return eventId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    /**
     * 事件类型标识，用于路由
     */
    public abstract String eventType();
}
