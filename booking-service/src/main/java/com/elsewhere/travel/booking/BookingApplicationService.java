package com.elsewhere.travel.booking;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.time.Instant;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingApplicationService {
    private final BookingRepository bookings;
    private final OfferCatalogClient offers;
    private final ApplicationEventPublisher events;

    public BookingApplicationService(BookingRepository bookings, OfferCatalogClient offers,
                                     ApplicationEventPublisher events) {
        this.bookings = bookings;
        this.offers = offers;
        this.events = events;
    }

    @Transactional
    public CreationResult create(String userEmail, String idempotencyKey, CreateBookingRequest request) {
        String normalizedEmail = normalizeEmail(userEmail);
        String normalizedKey = idempotencyKey.trim();
        var existing = bookings.findByIdempotencyKey(normalizedKey);
        if (existing.isPresent()) {
            BookingRecord booking = existing.get();
            if (!booking.getUserEmail().equalsIgnoreCase(normalizedEmail)
                    || !booking.getOfferId().equals(request.offerId())
                    || !booking.getOfferType().equals(request.type())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The idempotency key was already used for a different booking request.");
            }
            return new CreationResult(booking, false);
        }

        OfferCatalogClient.Offer offer = offers.search(request.type(), null).stream()
                .filter(candidate -> candidate.id().equals(request.offerId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel offer not found."));

        BookingRecord booking = new BookingRecord();
        booking.setId(UUID.randomUUID());
        booking.setUserEmail(normalizedEmail);
        booking.setOfferId(offer.id());
        booking.setOfferType(offer.type());
        booking.setTotalAmount(offer.price());
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setIdempotencyKey(normalizedKey);
        booking.setCreatedAt(Instant.now());
        BookingRecord saved = bookings.saveAndFlush(booking);
        events.publishEvent(new BookingCreatedEvent(saved.getId(), saved.getUserEmail(), saved.getStatus().name()));
        return new CreationResult(saved, true);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findForUser(String userEmail) {
        return bookings.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(normalizeEmail(userEmail))
                .stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse findForUser(UUID id, String userEmail) {
        BookingRecord booking = bookings.findById(id)
                .filter(record -> record.getUserEmail().equalsIgnoreCase(normalizeEmail(userEmail)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        return BookingResponse.from(booking);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public record CreateBookingRequest(String offerId, String type) {}
    public record CreationResult(BookingRecord booking, boolean created) {}
}
