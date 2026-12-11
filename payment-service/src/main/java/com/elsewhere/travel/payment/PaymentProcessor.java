package com.elsewhere.travel.payment;

import java.math.BigDecimal;

public interface PaymentProcessor {
    ProcessingResult process(BigDecimal amount, String currency, String idempotencyKey);

    record ProcessingResult(PaymentStatus status, String transactionReference) {}
}
