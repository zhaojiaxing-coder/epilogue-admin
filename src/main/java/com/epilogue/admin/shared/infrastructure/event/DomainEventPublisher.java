package com.epilogue.admin.shared.infrastructure.event;

import com.epilogue.admin.shared.domain.DomainEvent;
import java.util.List;

/**
 * 领域事件发布器接口 — 定义在共享内核，由基础设施层实现
 *
 * @author epilogue
 */
public interface DomainEventPublisher {

    /**
     * 发布领域事件（先写入发件箱，再异步发送）
     */
    void publish(List<DomainEvent> events);
}
