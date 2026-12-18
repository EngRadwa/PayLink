package com.PayLink.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMessagingConfig {
    public static final String PAYMENT_EVENTS_QUEUE = "paylink.payment.events";
    @Bean public Queue paymentEventsQueue() { return new Queue(PAYMENT_EVENTS_QUEUE, true); }
}
