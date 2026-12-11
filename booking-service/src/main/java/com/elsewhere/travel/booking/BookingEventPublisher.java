package com.elsewhere.travel.booking;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookingEventPublisher {
    private static final Logger logger = LoggerFactory.getLogger(BookingEventPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;

    public BookingEventPublisher(KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
        this.kafka = kafka;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(BookingCreatedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafka.send("booking-events", event.bookingId().toString(), payload)
                    .whenComplete((result, failure) -> {
                        if (failure != null) {
                            logger.error("Could not publish booking event for {}", event.bookingId(), failure);
                        }
                    });
        } catch (JsonProcessingException exception) {
            logger.error("Could not serialize booking event for {}", event.bookingId(), exception);
        }
    }
}
