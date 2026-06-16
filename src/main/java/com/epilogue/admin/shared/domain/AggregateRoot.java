package com.epilogue.admin.shared.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 聚合根基类 — 管理领域事件的收集与清理
 *
 * @param <ID> 聚合根标识类型
 * @author epilogue
 */
public abstract class AggregateRoot<ID extends Identifier> implements Serializable {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected AggregateRoot() {
    }

    /**
     * 注册领域事件（由子类在业务方法中调用）
     */
    public void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * 获取并清空领域事件（由应用层在持久化后调用）
     */
    public List<DomainEvent> pullDomainEvents() {
        if (domainEvents.isEmpty()) {
            return Collections.emptyList();
        }
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return Collections.unmodifiableList(events);
    }

    public abstract ID getId();
}
