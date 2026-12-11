package com.elsewhere.travel.payment;

import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentApplicationService {
    private final PaymentRepository payments;
    private final BookingServiceClient bookings;
    private final PaymentProcessor processor;

    public PaymentApplicationService(PaymentRepository payments, BookingServiceClient bookings, PaymentProcessor processor) {
        this.payments = payments;
        this.bookings = bookings;
        this.processor = processor;
    }

    public PaymentResult create(String userEmail, String authorization, String idempotencyKey, PaymentRequest request) {
        String normalizedEmail = normalizeEmail(userEmail);
        String normalizedKey = idempotencyKey.trim();
        String currency = request.currency().toUpperCase(Locale.ROOT);

        var existing = payments.findByIdempotencyKey(normalizedKey);
        if (existing.isPresent()) {
            PaymentRecord payment = existing.get();
            if (!payment.getUserEmail().equalsIgnoreCase(normalizedEmail)
                    || !payment.getBookingId().equals(request.bookingId())
                    || !payment.getCurrency().equals(currency)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The idempotency key was already used for a different payment request.");
            }
            return new PaymentResult(PaymentResponse.from(payment), false);
        }

        var existingBookingPayment = payments.findByBookingId(request.bookingId());
        if (existingBookingPayment.isPresent()) {
            PaymentRecord payment = existingBookingPayment.get();
            if (!payment.getUserEmail().equalsIgnoreCase(normalizedEmail)
                    || !payment.getCurrency().equals(currency)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This booking already has a payment in a different state or currency.");
            }
            return new PaymentResult(PaymentResponse.from(payment), false);
        }

        BookingServiceClient.BookingResponse booking = bookings.findById(request.bookingId(), authorization);
        if (!booking.userEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found.");
        }
        if (!"PENDING_PAYMENT".equals(booking.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This booking is not awaiting payment.");
        }

        String processorKey = "booking-" + booking.id();
        PaymentProcessor.ProcessingResult processing = processor.process(
            booking.totalAmount(), currency, processorKey);
        PaymentRecord payment = new PaymentRecord();
        payment.setBookingId(booking.id());
        payment.setUserEmail(normalizedEmail);
        payment.setAmount(booking.totalAmount());
        payment.setCurrency(currency);
        payment.setStatus(processing.status());
        payment.setTransactionReference(processing.transactionReference());
        payment.setIdempotencyKey(normalizedKey);
        return new PaymentResult(PaymentResponse.from(payments.saveAndFlush(payment)), true);
    }

    public PaymentResponse findForUser(UUID id, String userEmail) {
        PaymentRecord payment = payments.findByIdAndUserEmailIgnoreCase(id, normalizeEmail(userEmail))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
        return PaymentResponse.from(payment);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public record PaymentRequest(UUID bookingId, String currency) {}
    public record PaymentResult(PaymentResponse payment, boolean created) {}
}
