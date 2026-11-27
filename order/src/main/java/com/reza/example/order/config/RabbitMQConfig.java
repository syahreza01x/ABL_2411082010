package com.reza.example.order.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ORDER_QUEUE = "order-email-queue";
    public static final String SYNC_QUEUE = "order-sync-queue";

    @Bean
    public Queue orderEmailQueue() {
        return new Queue(ORDER_QUEUE, true);
    }

    @Bean
    public Queue orderSyncQueue() {
        return new Queue(SYNC_QUEUE, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
