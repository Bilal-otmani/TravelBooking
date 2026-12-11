package com.elsewhere.travel.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(UUID id, UUID bookingId, BigDecimal amount, String currency,
                              PaymentStatus status, Instant createdAt) {
    static PaymentResponse from(PaymentRecord payment) {
        return new PaymentResponse(payment.getId(), payment.getBookingId(), payment.getAmount(),
                payment.getCurrency(), payment.getStatus(), payment.getCreatedAt());
    }
}
