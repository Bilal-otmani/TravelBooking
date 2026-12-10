package com.elsewhere.travel.notification;

import java.util.List;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingEventListener {
    private final NotificationRepository notifications;

    public BookingEventListener(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @KafkaListener(topics = "booking-events", groupId = "notification-service")
    public void receive(String payload) {
        NotificationRecord event = new NotificationRecord();
        event.event = payload;
        notifications.save(event);
    }

    public List<NotificationRecord> recent() {
        return notifications.findTop100ByOrderByReceivedAtDesc();
    }
}
