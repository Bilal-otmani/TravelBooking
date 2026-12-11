package com.elsewhere.travel.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationServiceTest {
    @Mock
    private PaymentRepository payments;
    @Mock
    private BookingServiceClient bookings;
    @Mock
    private PaymentProcessor processor;

    private PaymentApplicationService service;
    private final UUID bookingId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new PaymentApplicationService(payments, bookings, processor);
    }

    @Test
    void chargesTheCatalogBookingAmountAndPersistsTheOwner() {
        BigDecimal bookingAmount = new BigDecimal("429.00");
        when(payments.findByIdempotencyKey("payment-123")).thenReturn(Optional.empty());
        when(payments.findByBookingId(bookingId)).thenReturn(Optional.empty());
        when(bookings.findById(bookingId, "Bearer token")).thenReturn(new BookingServiceClient.BookingResponse(
                bookingId, "traveller@example.com", "flight-lisbon", "FLIGHT", "PENDING_PAYMENT",
                bookingAmount, Instant.now(), 0));
        when(processor.process(bookingAmount, "USD", "booking-" + bookingId))
                .thenReturn(new PaymentProcessor.ProcessingResult(PaymentStatus.SIMULATED_SUCCEEDED, "demo-tx"));
        when(payments.saveAndFlush(any(PaymentRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentApplicationService.PaymentResult result = service.create("traveller@example.com", "Bearer token",
                "payment-123", new PaymentApplicationService.PaymentRequest(bookingId, "usd"));

        assertTrue(result.created());
        assertEquals(bookingAmount, result.payment().amount());
        assertEquals(PaymentStatus.SIMULATED_SUCCEEDED, result.payment().status());
        verify(processor).process(bookingAmount, "USD", "booking-" + bookingId);
    }

    @Test
    void samePaymentIdempotencyKeyDoesNotProcessTwice() {
        PaymentRecord existing = new PaymentRecord();
        existing.setId(UUID.randomUUID());
        existing.setBookingId(bookingId);
        existing.setUserEmail("traveller@example.com");
        existing.setCurrency("USD");
        existing.setAmount(new BigDecimal("429.00"));
        existing.setStatus(PaymentStatus.SIMULATED_SUCCEEDED);
        existing.setCreatedAt(Instant.now());
        when(payments.findByIdempotencyKey("payment-123")).thenReturn(Optional.of(existing));

        PaymentApplicationService.PaymentResult result = service.create("traveller@example.com", "Bearer token",
                "payment-123", new PaymentApplicationService.PaymentRequest(bookingId, "USD"));

        assertFalse(result.created());
        assertEquals(existing.getId(), result.payment().id());
        verify(processor, never()).process(any(), any(), any());
        verify(bookings, never()).findById(any(), any());
    }

    @Test
    void cannotPayAnotherUsersBooking() {
        when(payments.findByIdempotencyKey("payment-123")).thenReturn(Optional.empty());
        when(bookings.findById(bookingId, "Bearer token")).thenReturn(new BookingServiceClient.BookingResponse(
                bookingId, "someone-else@example.com", "flight-lisbon", "FLIGHT", "PENDING_PAYMENT",
                new BigDecimal("429.00"), Instant.now(), 0));

        assertThrows(ResponseStatusException.class, () -> service.create("traveller@example.com", "Bearer token",
                "payment-123", new PaymentApplicationService.PaymentRequest(bookingId, "USD")));
        verify(processor, never()).process(any(), any(), any());
    }

        @Test
        void cannotCreateAnotherPaymentForAnAlreadyPaidBookingWithANewKey() {
                PaymentRecord existing = new PaymentRecord();
                existing.setId(UUID.randomUUID());
                existing.setBookingId(bookingId);
                existing.setUserEmail("traveller@example.com");
                existing.setCurrency("USD");
                existing.setAmount(new BigDecimal("429.00"));
                existing.setStatus(PaymentStatus.SIMULATED_SUCCEEDED);
                existing.setCreatedAt(Instant.now());
                when(payments.findByIdempotencyKey("new-payment-key")).thenReturn(Optional.empty());
                when(payments.findByBookingId(bookingId)).thenReturn(Optional.of(existing));

                PaymentApplicationService.PaymentResult result = service.create("traveller@example.com", "Bearer token",
                                "new-payment-key", new PaymentApplicationService.PaymentRequest(bookingId, "USD"));

                assertFalse(result.created());
                assertEquals(existing.getId(), result.payment().id());
                verify(processor, never()).process(any(), any(), any());
                verify(bookings, never()).findById(any(), any());
        }
}
