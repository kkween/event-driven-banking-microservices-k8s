package com.bank.account.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "account_outbox_events")
public class OutboxEvent {
    @Id
    private UUID id;
    private String topic;
    private String eventKey;
    @Column(columnDefinition = "TEXT")
    private String payload;
    private boolean published;
    private Instant createdAt = Instant.now();

    public OutboxEvent() {}
    public OutboxEvent(UUID id, String topic, String eventKey, String payload, boolean published) {
        this.id = id;
        this.topic = topic;
        this.eventKey = eventKey;
        this.payload = payload;
        this.published = published;
    }

    public UUID getId() { return id; }
    public String getTopic() { return topic; }
    public String getEventKey() { return eventKey; }
    public String getPayload() { return payload; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
}
