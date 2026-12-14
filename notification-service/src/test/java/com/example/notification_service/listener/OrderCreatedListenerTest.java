package com.example.notification_service.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.notification_service.model.Notification;
import com.example.notification_service.repository.NotificationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OrderCreatedListenerTest {
    private final NotificationRepository notificationRepository =
        org.mockito.Mockito.mock(NotificationRepository.class);
    private final OrderCreatedListener listener =
        new OrderCreatedListener(
            notificationRepository,
            new ObjectMapper().registerModule(new JavaTimeModule())
        );

    @Test
    void savesAFormattedUnreadNotificationForAnOrderEvent() {
        when(notificationRepository.existsByOrderId(1042L)).thenReturn(false);

        listener.receive("""
            {"orderId":1042,"productId":7,"productName":"Insulated Water Bottle",
             "quantity":2,"totalPrice":49.98,"createdAt":"2026-12-13T23:00:00Z"}
            """);

        ArgumentCaptor<Notification> notification = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notification.capture());
        assertEquals(1042L, notification.getValue().getOrderId());
        assertEquals(
            "Order #1042 confirmed: 2 × Insulated Water Bottle, $49.98",
            notification.getValue().getMessage()
        );
        assertEquals(Instant.parse("2026-12-13T23:00:00Z"), notification.getValue().getCreatedAt());
        assertFalse(notification.getValue().isRead());
    }

    @Test
    void ignoresRedeliveredOrderEvents() {
        when(notificationRepository.existsByOrderId(1042L)).thenReturn(true);

        listener.receive("""
            {"orderId":1042,"productId":7,"productName":"Insulated Water Bottle",
             "quantity":2,"totalPrice":49.98,"createdAt":"2026-12-13T23:00:00Z"}
            """);

        verify(notificationRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
