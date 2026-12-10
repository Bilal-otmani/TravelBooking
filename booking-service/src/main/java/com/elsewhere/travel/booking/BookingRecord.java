package com.elsewhere.travel.booking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class BookingRecord {
    @Id
    public UUID id;
    @Column(name = "user_email", nullable = false)
    public String userEmail;
    @Column(name = "offer_id", nullable = false)
    public String offerId;
    @Column(nullable = false)
    public String status;
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    public BigDecimal totalAmount;
    @Column(name = "created_at", nullable = false)
    public Instant createdAt;

    @PrePersist
    void initialize() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }
}
