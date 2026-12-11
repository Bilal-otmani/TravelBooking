package com.elsewhere.travel.payment;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class PaymentProcessorConfiguration {
    @Bean
    @ConditionalOnMissingBean(PaymentProcessor.class)
    PaymentProcessor simulatedPaymentProcessor() {
        return new SimulatedPaymentProcessor();
    }
}
