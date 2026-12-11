package com.elsewhere.travel.payment;

import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentRecord, UUID> {
	Optional<PaymentRecord> findByIdempotencyKey(String idempotencyKey);
	Optional<PaymentRecord> findByBookingId(UUID bookingId);
	Optional<PaymentRecord> findByIdAndUserEmailIgnoreCase(UUID id, String userEmail);
}
