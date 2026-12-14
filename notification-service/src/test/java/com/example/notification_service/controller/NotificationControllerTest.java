package com.example.notification_service.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.notification_service.model.Notification;
import com.example.notification_service.repository.NotificationRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class NotificationControllerTest {
    private final NotificationRepository notificationRepository =
        org.mockito.Mockito.mock(NotificationRepository.class);
    private final NotificationController controller = new NotificationController(notificationRepository);

    @Test
    void listsNotificationsInRepositoryDefinedNewestFirstOrder() {
        controller.getNotifications();

        verify(notificationRepository).findAllByOrderByCreatedAtDescIdDesc();
    }

    @Test
    void marksAnExistingNotificationAsRead() {
        Notification notification =
            new Notification(1042L, "Order #1042 confirmed", Instant.parse("2026-12-13T23:00:00Z"));
        when(notificationRepository.findById(5L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification)).thenReturn(notification);

        Notification updated = controller.markAsRead(5L);

        assertTrue(updated.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void returnsNotFoundForAnUnknownNotification() {
        when(notificationRepository.findById(5L)).thenReturn(Optional.empty());

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class, () -> controller.markAsRead(5L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
