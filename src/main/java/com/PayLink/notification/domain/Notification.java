package com.PayLink.notification.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notification_payment", columnList = "payment_id"))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "payment_id", nullable = false, length = 100)
    private String paymentId;
    @Column(nullable = false, length = 200)
    private String recipient;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private NotificationChannel channel;
    @Column(nullable = false, length = 100)
    private String templateKey;
    @Column(nullable = false, length = 2000)
    private String message;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private NotificationStatus status = NotificationStatus.PENDING;
    @Column(nullable = false)
    private int attempts;
    @Column(length = 1000)
    private String lastError;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
    private Instant sentAt;

    protected Notification() { }
    public Notification(String paymentId, String recipient, NotificationChannel channel, String templateKey, String message) {
        this.paymentId = paymentId; this.recipient = recipient; this.channel = channel;
        this.templateKey = templateKey; this.message = message;
    }
    public void recordAttempt() { attempts++; }
    public void markSent() { status = NotificationStatus.SENT; sentAt = Instant.now(); lastError = null; }
    public void markUndelivered(String error) { status = NotificationStatus.UNDELIVERED; lastError = error; }
    public UUID getId() { return id; }
    public String getPaymentId() { return paymentId; }
    public String getRecipient() { return recipient; }
    public NotificationChannel getChannel() { return channel; }
    public String getTemplateKey() { return templateKey; }
    public String getMessage() { return message; }
    public NotificationStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public String getLastError() { return lastError; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSentAt() { return sentAt; }
}
