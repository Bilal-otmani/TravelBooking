package com.elsewhere.travel.booking;

import java.util.UUID;

public record BookingCreatedEvent(UUID bookingId, String userEmail, String status) {}
