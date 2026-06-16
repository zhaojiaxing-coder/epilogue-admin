package com.epilogue.admin.shared.infrastructure.event;

import com.epilogue.admin.shared.domain.DomainEvent;
import java.util.List;

/**
 * 发件箱仓储接口 — 保证事件不丢失
 *
 * @author epilogue
 */
public interface OutboxRepository {

    /**
     * 批量保存事件到发件箱表
     */
    void saveAll(List<DomainEvent> events);

    /**
     * 查询待发送的事件
     */
    List<OutboxMessage> findPending(int limit);

    /**
     * 标记事件为已发送
     */
    void markAsSent(String eventId);

    /**
     * 标记事件发送失败
     */
    void markAsFailed(String eventId, String errorMsg);
}
