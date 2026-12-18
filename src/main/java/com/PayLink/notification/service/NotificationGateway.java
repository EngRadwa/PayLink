package com.PayLink.notification.service;

import com.PayLink.notification.domain.NotificationChannel;

public interface NotificationGateway {
    NotificationChannel channel();
    void send(String recipient, String message);
}
