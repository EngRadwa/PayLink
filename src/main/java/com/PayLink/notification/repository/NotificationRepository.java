package com.PayLink.notification.repository;

import com.PayLink.notification.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByPaymentIdOrderByCreatedAtDesc(String paymentId);
}
