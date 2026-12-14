package com.example.notification_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Configuration for RabbitMQ order events
@Configuration
public class OrderEventsConfig {
    @Bean
    TopicExchange ordersExchange(@Value("${app.events.orders-exchange}") String exchange) {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    Queue orderCreatedQueue(@Value("${app.events.order-created-queue}") String queue) {
        return new Queue(queue, true);
    }

    @Bean
    Binding orderCreatedBinding(
        Queue orderCreatedQueue,
        TopicExchange ordersExchange,
        @Value("${app.events.order-created-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(orderCreatedQueue).to(ordersExchange).with(routingKey);
    }
}
