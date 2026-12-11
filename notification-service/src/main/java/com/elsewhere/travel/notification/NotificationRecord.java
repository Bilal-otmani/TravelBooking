package com.elsewhere.travel.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_events")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationRecord {
    @Id
    private UUID id;
    @Column(nullable = false, length = 4000)
    private String event;
    @Column(name = "user_email", nullable = false)
    private String userEmail;
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @PrePersist
    void initialize() {
        if (id == null) id = UUID.randomUUID();
        if (receivedAt == null) receivedAt = Instant.now();
    }
}
