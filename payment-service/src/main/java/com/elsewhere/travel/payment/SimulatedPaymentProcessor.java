package com.elsewhere.travel.payment;

import java.math.BigDecimal;
import java.util.UUID;

public class SimulatedPaymentProcessor implements PaymentProcessor {
    @Override
    public ProcessingResult process(BigDecimal amount, String currency, String idempotencyKey) {
        return new ProcessingResult(PaymentStatus.SIMULATED_SUCCEEDED,
                "demo-" + UUID.nameUUIDFromBytes(idempotencyKey.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
}
