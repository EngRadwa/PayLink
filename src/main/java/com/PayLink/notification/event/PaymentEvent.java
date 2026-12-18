package com.PayLink.notification.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(String eventId, String eventType, String paymentId, String customerId,
                           String recipient, BigDecimal amount, String currency, Instant occurredAt) { }
