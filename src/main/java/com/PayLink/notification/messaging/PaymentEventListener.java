package com.PayLink.notification.messaging;

import com.PayLink.notification.domain.NotificationChannel;
import com.PayLink.notification.event.PaymentEvent;
import com.PayLink.notification.service.MessageTemplateService;
import com.PayLink.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {
    private final NotificationService notifications;
    private final MessageTemplateService templates;
    public PaymentEventListener(NotificationService notifications, MessageTemplateService templates) {
        this.notifications = notifications; this.templates = templates;
    }
    @RabbitListener(queues = "paylink.payment.events")
    public void onPaymentEvent(PaymentEvent event) {
        if (!"PAYMENT_COMPLETED".equals(event.eventType()) && !"PAYMENT_FAILED".equals(event.eventType())) return;
        if (event.recipient() == null || event.recipient().isBlank()) return;
        String message = templates.render(event.eventType(), event.paymentId(), event.amount(), event.currency());
        notifications.send(event.paymentId(), event.recipient(), NotificationChannel.SMS, event.eventType(), message);
    }
}
