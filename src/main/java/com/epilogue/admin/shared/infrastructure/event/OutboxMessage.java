package com.epilogue.admin.shared.infrastructure.event;

import java.time.LocalDateTime;

/**
 * 发件箱消息实体
 *
 * @author epilogue
 */
public class OutboxMessage {

    private Long id;
    private String eventId;
    private String eventType;
    private String payload;
    private String status; // PENDING / SENT / FAILED
    private String errorMsg;
    private LocalDateTime createTime;
    private LocalDateTime sentTime;

    public OutboxMessage() {
    }

    public OutboxMessage(String eventId, String eventType, String payload) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.payload = payload;
        this.status = "PENDING";
        this.createTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getErrorMsg() { return errorMsg; }
    public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getSentTime() { return sentTime; }
    public void setSentTime(LocalDateTime sentTime) { this.sentTime = sentTime; }
}
