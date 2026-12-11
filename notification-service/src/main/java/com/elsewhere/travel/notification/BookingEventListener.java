package com.elsewhere.travel.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingEventListener {
    private final NotificationRepository notifications;
    private final ObjectMapper objectMapper;

    public BookingEventListener(NotificationRepository notifications, ObjectMapper objectMapper) {
        this.notifications = notifications;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "booking-events", groupId = "notification-service")
    public void receive(String payload) {
        try {
            BookingEvent event = objectMapper.readValue(payload, BookingEvent.class);
            NotificationRecord notification = new NotificationRecord();
            notification.setEvent(payload);
            notification.setUserEmail(event.userEmail().trim().toLowerCase(Locale.ROOT));
            notifications.save(notification);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Booking event payload is invalid.", exception);
        }
    }

    public List<NotificationRecord> recentForUser(String email) {
        return notifications.findTop100ByUserEmailIgnoreCaseOrderByReceivedAtDesc(email.trim());
    }

    public record BookingEvent(UUID bookingId, String userEmail, String status) {}
}
