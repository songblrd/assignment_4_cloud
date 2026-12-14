package com.example.notification_service.repository;

import com.example.notification_service.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByOrderId(Long orderId);

    List<Notification> findAllByOrderByCreatedAtDescIdDesc();
}
