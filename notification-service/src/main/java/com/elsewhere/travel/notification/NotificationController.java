package com.elsewhere.travel.notification;

import java.util.List;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final BookingEventListener events;

    public NotificationController(BookingEventListener events) {
        this.events = events;
    }

    @GetMapping
    public ResponseEntity<List<NotificationRecord>> recent(Principal principal) {
        return ResponseEntity.ok(events.recentForUser(principal.getName()));
    }
}
