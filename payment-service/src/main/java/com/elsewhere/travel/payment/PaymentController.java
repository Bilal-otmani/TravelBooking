package com.elsewhere.travel.payment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository payments;

    public PaymentController(PaymentRepository payments) {
        this.payments = payments;
    }

    @PostMapping
    public PaymentRecord create(@Valid @RequestBody PaymentRequest request) {
        PaymentRecord payment = new PaymentRecord();
        payment.bookingId = request.bookingId();
        payment.amount = request.amount();
        payment.currency = request.currency().toUpperCase();
        payment.status = "SIMULATED_SUCCEEDED";
        return payments.save(payment);
    }

    @GetMapping("/{id}")
    public PaymentRecord byId(@PathVariable UUID id) {
        return payments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
    }

    public record PaymentRequest(@NotNull UUID bookingId, @NotNull @Positive BigDecimal amount,
                                 @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency) {}
}
