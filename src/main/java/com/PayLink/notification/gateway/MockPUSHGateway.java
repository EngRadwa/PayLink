package com.PayLink.notification.gateway;

import com.PayLink.notification.domain.NotificationChannel;
import com.PayLink.notification.service.NotificationGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MockPUSHGateway implements NotificationGateway {
    private static final Logger log = LoggerFactory.getLogger(MockPUSHGateway.class);
    @Override public NotificationChannel channel() { return NotificationChannel.PUSH; }
    @Override public void send(String recipient, String message) {
        log.info("MOCK PUSH to {}: {}", recipient, message);
    }
}
