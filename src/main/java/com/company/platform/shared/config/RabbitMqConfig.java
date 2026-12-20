package com.company.platform.shared.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Optional RabbitMQ topology activated only when app.messaging.rabbitmq.enabled=true.
 * In-process Spring Modulith transactional events remain the default intra-monolith bus.
 */
@Configuration
@ConditionalOnProperty(name = "app.messaging.rabbitmq.enabled", havingValue = "true")
public class RabbitMqConfig {

    @Bean
    public TopicExchange platformEventsExchange(
            @Value("${app.messaging.rabbitmq.exchange:platform.events}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue notificationQueue(
            @Value("${app.messaging.rabbitmq.notification-queue:platform.notifications}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    public Queue auditQueue(
            @Value("${app.messaging.rabbitmq.audit-queue:platform.audit}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(notificationQueue).to(platformEventsExchange).with("notification.#");
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(auditQueue).to(platformEventsExchange).with("audit.#");
    }

    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
