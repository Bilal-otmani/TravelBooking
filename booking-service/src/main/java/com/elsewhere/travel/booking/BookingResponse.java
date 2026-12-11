package com.elsewhere.travel.booking;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BookingResponse(UUID id, String userEmail, String offerId, String offerType,
                  BookingStatus status, BigDecimal totalAmount,
                              Instant createdAt, long version) {
    static BookingResponse from(BookingRecord booking) {
    return new BookingResponse(booking.getId(), booking.getUserEmail(), booking.getOfferId(),
        booking.getOfferType(), booking.getStatus(),
                booking.getTotalAmount(), booking.getCreatedAt(), booking.getVersion());
    }
}
