package com.elsewhere.travel.payment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.security.Principal;
import java.util.UUID;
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
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentApplicationService payments;

    public PaymentController(PaymentApplicationService payments) {
        this.payments = payments;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(Principal principal,
            @RequestHeader("Authorization") String authorization,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 128) String idempotencyKey,
            @Valid @RequestBody PaymentRequest request) {
        PaymentApplicationService.PaymentResult result = payments.create(principal.getName(), authorization,
                idempotencyKey, new PaymentApplicationService.PaymentRequest(request.bookingId(), request.currency()));
        if (!result.created()) return ResponseEntity.ok(result.payment());
        return ResponseEntity.created(URI.create("/api/payments/" + result.payment().id())).body(result.payment());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> byId(@PathVariable UUID id, Principal principal) {
        return ResponseEntity.ok(payments.findForUser(id, principal.getName()));
    }

    public record PaymentRequest(@NotNull UUID bookingId,
                                 @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency) {}
}
