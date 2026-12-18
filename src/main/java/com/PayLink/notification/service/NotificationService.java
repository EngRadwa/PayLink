package com.PayLink.notification.service;

import com.PayLink.notification.domain.*;
import com.PayLink.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class NotificationService {
    public static final int MAX_ATTEMPTS = 3;
    private final NotificationRepository repository;
    private final Map<NotificationChannel, NotificationGateway> gateways;
    public NotificationService(NotificationRepository repository, List<NotificationGateway> gateways) {
        this.repository = repository;
        this.gateways = new EnumMap<>(NotificationChannel.class);
        gateways.forEach(gateway -> this.gateways.put(gateway.channel(), gateway));
    }
    @Transactional
    public Notification send(String paymentId, String recipient, NotificationChannel channel, String templateKey, String message) {
        Notification notification = repository.save(new Notification(paymentId, recipient, channel, templateKey, message));
        deliver(notification);
        return repository.save(notification);
    }
    @Transactional
    public Notification retry(UUID id) {
        Notification notification = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Notification not found: " + id));
        if (notification.getStatus() != NotificationStatus.UNDELIVERED || notification.getAttempts() >= MAX_ATTEMPTS) {
            throw new IllegalStateException("Notification is not eligible for retry");
        }
        notification = deliver(notification);
        return repository.save(notification);
    }
    private Notification deliver(Notification notification) {
        while (notification.getAttempts() < MAX_ATTEMPTS && notification.getStatus() != NotificationStatus.SENT) {
            notification.recordAttempt();
            try {
                NotificationGateway gateway = gateways.get(notification.getChannel());
                if (gateway == null) throw new IllegalStateException("No gateway configured for " + notification.getChannel());
                gateway.send(notification.getRecipient(), notification.getMessage());
                notification.markSent();
            } catch (RuntimeException exception) {
                notification.markUndelivered(exception.getMessage());
            }
        }
        return notification;
    }
    @Transactional(readOnly = true)
    public List<Notification> findByPayment(String paymentId) { return repository.findByPaymentIdOrderByCreatedAtDesc(paymentId); }
}
