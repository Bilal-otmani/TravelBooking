package com.elsewhere.travel.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingApplicationService bookings;

    public BookingController(BookingApplicationService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> create(Principal principal,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 128) String idempotencyKey,
            @Valid @RequestBody CreateBookingRequest request) {
        BookingApplicationService.CreationResult result = bookings.create(
                principal.getName(), idempotencyKey, new BookingApplicationService.CreateBookingRequest(
                        request.offerId(), request.type().toUpperCase(java.util.Locale.ROOT)));
        BookingResponse response = BookingResponse.from(result.booking());
        if (!result.created()) return ResponseEntity.ok(response);
        return ResponseEntity.created(URI.create("/api/bookings/" + response.id())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> byUser(Principal principal) {
        return ResponseEntity.ok(bookings.findForUser(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> byId(@PathVariable UUID id, Principal principal) {
        return ResponseEntity.ok(bookings.findForUser(id, principal.getName()));
    }

    public record CreateBookingRequest(@NotBlank @Size(max = 100) String offerId,
                                       @NotBlank @Pattern(regexp = "(?i)FLIGHT|STAY") String type) {}
}
