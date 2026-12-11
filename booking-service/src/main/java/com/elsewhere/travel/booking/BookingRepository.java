package com.elsewhere.travel.booking;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<BookingRecord, UUID> {
    List<BookingRecord> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String userEmail);
    Optional<BookingRecord> findByIdempotencyKey(String idempotencyKey);
}
