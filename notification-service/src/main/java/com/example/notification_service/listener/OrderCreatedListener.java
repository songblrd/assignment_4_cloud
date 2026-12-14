package com.example.notification_service.listener;

import com.example.notification_service.dto.OrderCreatedMessage;
import com.example.notification_service.model.Notification;
import com.example.notification_service.repository.NotificationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.RoundingMode;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// Listens for order-created events and creates notifications
@Component
public class OrderCreatedListener {
    private static final Logger logger = LoggerFactory.getLogger(OrderCreatedListener.class);

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public OrderCreatedListener(NotificationRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    // Listens for order-created events from RabbitMQ
    @RabbitListener(queues = "${app.events.order-created-queue}")
    public void receive(String payload) {
        final OrderCreatedMessage event;
        try {
            event = objectMapper.readValue(payload, OrderCreatedMessage.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Invalid order-created event payload", ex);
        }

        if (notificationRepository.existsByOrderId(event.orderId())) {
            return;
        }
        Notification notification = new Notification(
            event.orderId(),
            "Order #" + event.orderId() + " confirmed: "
                + event.quantity() + " × " + event.productName() + ", $"
                + event.totalPrice().setScale(2, RoundingMode.HALF_UP).toPlainString(),
            event.createdAt()
        );
        notificationRepository.save(notification);
        logger.info("Notification email message: {}", notification.getMessage());
    }
}
