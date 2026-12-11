package com.elsewhere.travel.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "booking-service", fallback = BookingServiceFallback.class)
public interface BookingServiceClient {
    @GetMapping("/api/bookings/{id}")
    BookingResponse findById(@PathVariable UUID id, @RequestHeader("Authorization") String authorization);

    record BookingResponse(UUID id, String userEmail, String offerId, String offerType, String status,
                           BigDecimal totalAmount, Instant createdAt, long version) {}
}
