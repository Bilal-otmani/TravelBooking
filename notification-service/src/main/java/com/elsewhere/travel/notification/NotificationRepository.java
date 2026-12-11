package com.elsewhere.travel.notification;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<NotificationRecord, UUID> {
    List<NotificationRecord> findTop100ByUserEmailIgnoreCaseOrderByReceivedAtDesc(String userEmail);
}
