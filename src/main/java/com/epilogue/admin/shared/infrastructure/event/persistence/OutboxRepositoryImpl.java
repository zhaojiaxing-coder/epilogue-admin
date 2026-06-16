package com.epilogue.admin.shared.infrastructure.event.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.shared.domain.DomainEvent;
import com.epilogue.admin.shared.infrastructure.event.OutboxMessage;
import com.epilogue.admin.shared.infrastructure.event.OutboxRepository;
import com.epilogue.admin.shared.infrastructure.event.persistence.mapper.OutboxMessagePOMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class OutboxRepositoryImpl implements OutboxRepository {

    private static final Logger log = LoggerFactory.getLogger(OutboxRepositoryImpl.class);

    private final OutboxMessagePOMapper mapper;
    private final ObjectMapper objectMapper;

    public OutboxRepositoryImpl(OutboxMessagePOMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public void saveAll(List<DomainEvent> events) {
        for (DomainEvent event : events) {
            OutboxMessagePO po = new OutboxMessagePO();
            po.setEventId(event.getEventId());
            po.setEventType(event.eventType());
            po.setPayload(serialize(event));
            po.setStatus("PENDING");
            po.setCreateTime(LocalDateTime.now());
            mapper.insert(po);
        }
    }

    @Override
    public List<OutboxMessage> findPending(int limit) {
        LambdaQueryWrapper<OutboxMessagePO> w = new LambdaQueryWrapper<>();
        w.eq(OutboxMessagePO::getStatus, "PENDING")
         .orderByAsc(OutboxMessagePO::getCreateTime)
         .last("LIMIT " + limit);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void markAsSent(String eventId) {
        LambdaQueryWrapper<OutboxMessagePO> w = new LambdaQueryWrapper<>();
        w.eq(OutboxMessagePO::getEventId, eventId);
        OutboxMessagePO po = new OutboxMessagePO();
        po.setStatus("SENT");
        po.setSentTime(LocalDateTime.now());
        mapper.update(po, w);
    }

    @Override
    public void markAsFailed(String eventId, String errorMsg) {
        LambdaQueryWrapper<OutboxMessagePO> w = new LambdaQueryWrapper<>();
        w.eq(OutboxMessagePO::getEventId, eventId);
        OutboxMessagePO po = new OutboxMessagePO();
        po.setStatus("FAILED");
        po.setErrorMsg(errorMsg);
        mapper.update(po, w);
    }

    private String serialize(DomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("序列化领域事件失败: eventId={}", event.getEventId(), e);
            throw new RuntimeException("事件序列化失败", e);
        }
    }

    private OutboxMessage toDomain(OutboxMessagePO po) {
        OutboxMessage msg = new OutboxMessage();
        msg.setId(po.getId());
        msg.setEventId(po.getEventId());
        msg.setEventType(po.getEventType());
        msg.setPayload(po.getPayload());
        msg.setStatus(po.getStatus());
        msg.setErrorMsg(po.getErrorMsg());
        msg.setCreateTime(po.getCreateTime());
        msg.setSentTime(po.getSentTime());
        return msg;
    }
}
