package com.reza.product.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class RabbitMQConfig {

    public static final String SYNC_QUEUE = "produk-sync-queue";

    @Bean
    public Queue produkSyncQueue() {
        return new Queue(SYNC_QUEUE, true);
    }

    @Bean
    @Profile("rabbit-logging")
    public Declarables productLogTopology() {
        Queue queue = new Queue("produk-logs", true);
        DirectExchange exchange = new DirectExchange("produk-logs-exchange");
        return new Declarables(queue, exchange, BindingBuilder.bind(queue).to(exchange).with("produk.logs"));
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
