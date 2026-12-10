package com.elsewhere.travel.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository bookings;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;
    private final OfferCatalogClient offers;

    public BookingController(BookingRepository bookings, KafkaTemplate<String, String> kafka, ObjectMapper objectMapper,
                            OfferCatalogClient offers) {
        this.bookings = bookings;
        this.kafka = kafka;
        this.objectMapper = objectMapper;
        this.offers = offers;
    }

    @PostMapping
    @CircuitBreaker(name = "searchCatalog")
    public BookingRecord create(@RequestHeader("X-User-Email") String userEmail,
                               @Valid @RequestBody CreateBooking request) {
        OfferCatalogClient.Offer selectedOffer = offers.search(request.type(), null).stream()
                .filter(offer -> offer.id().equals(request.offerId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Travel offer not found."));
        BookingRecord booking = new BookingRecord();
        booking.userEmail = userEmail.trim().toLowerCase();
        booking.offerId = selectedOffer.id();
        booking.totalAmount = selectedOffer.price();
        booking.status = "PENDING_PAYMENT";
        BookingRecord saved = bookings.save(booking);
        try {
            kafka.send("booking-events", saved.id.toString(), objectMapper.writeValueAsString(
                    Map.of("bookingId", saved.id, "userEmail", saved.userEmail, "status", saved.status)));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not publish booking event.", exception);
        }
        return saved;
    }

    @GetMapping
    public List<BookingRecord> byUser(@RequestHeader("X-User-Email") String email) {
        return bookings.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @GetMapping("/{id}")
    public BookingRecord byId(@PathVariable java.util.UUID id) {
        return bookings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
    }

    public record CreateBooking(@NotBlank String offerId, @NotBlank String type) {}
}
