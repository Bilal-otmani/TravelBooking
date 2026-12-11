package com.elsewhere.travel.payment;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class BookingServiceFallback implements BookingServiceClient {
    @Override
    public BookingResponse findById(UUID id, String authorization) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Booking service is temporarily unavailable.");
    }
}
