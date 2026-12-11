package com.elsewhere.travel.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BookingApplicationServiceTest {
    @Mock
    private BookingRepository bookings;
    @Mock
    private OfferCatalogClient offers;
    @Mock
    private ApplicationEventPublisher events;

    private BookingApplicationService service;

    @BeforeEach
    void setUp() {
        service = new BookingApplicationService(bookings, offers, events);
    }

    @Test
    void createsBookingAtCatalogPriceAndPublishesAfterPersistence() {
        OfferCatalogClient.Offer offer = new OfferCatalogClient.Offer("flight-lisbon", "FLIGHT", "Lisbon",
                "Round trip", new BigDecimal("429.00"), "JFK", "LIS");
        when(bookings.findByIdempotencyKey("request-123")).thenReturn(Optional.empty());
        when(offers.search("FLIGHT", null)).thenReturn(List.of(offer));
        when(bookings.saveAndFlush(any(BookingRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingApplicationService.CreationResult result = service.create("TRAVELLER@example.com", "request-123",
                new BookingApplicationService.CreateBookingRequest("flight-lisbon", "FLIGHT"));

        assertTrue(result.created());
        assertEquals("traveller@example.com", result.booking().getUserEmail());
        assertEquals(new BigDecimal("429.00"), result.booking().getTotalAmount());
        assertEquals(BookingStatus.PENDING_PAYMENT, result.booking().getStatus());
        assertEquals("request-123", result.booking().getIdempotencyKey());
        verify(events).publishEvent(any(BookingCreatedEvent.class));
    }

    @Test
    void sameIdempotencyKeyReturnsExistingBookingWithoutCreatingAnother() {
        BookingRecord existing = new BookingRecord();
        existing.setId(UUID.randomUUID());
        existing.setIdempotencyKey("request-123");
        existing.setUserEmail("traveller@example.com");
        existing.setOfferId("flight-lisbon");
        existing.setOfferType("FLIGHT");
        existing.setStatus(BookingStatus.PENDING_PAYMENT);
        existing.setTotalAmount(new BigDecimal("429.00"));
        when(bookings.findByIdempotencyKey("request-123")).thenReturn(Optional.of(existing));

        BookingApplicationService.CreationResult result = service.create("traveller@example.com", "request-123",
                new BookingApplicationService.CreateBookingRequest("flight-lisbon", "FLIGHT"));

        assertFalse(result.created());
        assertEquals(existing.getId(), result.booking().getId());
        verify(offers, never()).search(any(), any());
        verify(bookings, never()).saveAndFlush(any());
    }

    @Test
    void idempotencyKeyCannotBeReusedForAnotherOfferOrOwner() {
        BookingRecord existing = new BookingRecord();
        existing.setIdempotencyKey("request-123");
        existing.setUserEmail("traveller@example.com");
        existing.setOfferId("flight-lisbon");
        existing.setOfferType("FLIGHT");
        when(bookings.findByIdempotencyKey("request-123")).thenReturn(Optional.of(existing));

        assertThrows(ResponseStatusException.class, () -> service.create("other@example.com", "request-123",
                new BookingApplicationService.CreateBookingRequest("flight-lisbon", "FLIGHT")));
        verify(offers, never()).search(any(), any());
    }
}
