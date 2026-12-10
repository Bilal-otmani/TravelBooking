package com.elsewhere.travel.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_events")
public class NotificationRecord {
    @Id
    public UUID id;
    @Column(nullable = false, columnDefinition = "text")
    public String event;
    @Column(name = "received_at", nullable = false)
    public Instant receivedAt;

    @PrePersist
    void initialize() {
        if (id == null) id = UUID.randomUUID();
        if (receivedAt == null) receivedAt = Instant.now();
    }
}
