package com.PayLink.notification.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;

@Service
public class MessageTemplateService {
    public String render(String eventType, String paymentId, BigDecimal amount, String currency) {
        String value = amount == null ? "" : amount.toPlainString() + " " + (currency == null ? "" : currency);
        return switch (eventType) {
            case "PAYMENT_COMPLETED" -> "Your PayLink payment " + paymentId + " was completed. Amount: " + value;
            case "PAYMENT_FAILED" -> "Your PayLink payment " + paymentId + " failed. Amount: " + value;
            default -> "Update for PayLink payment " + paymentId + ".";
        };
    }
}
