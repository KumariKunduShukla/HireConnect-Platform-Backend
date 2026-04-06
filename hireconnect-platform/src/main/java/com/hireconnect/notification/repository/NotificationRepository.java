package com.hireconnect.notification.repository;

import com.hireconnect.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    // Returns all notifications for a specific user
    List<Notification> findByUserId(int userId);

    // Filter notifications by user and whether they are read or unread
    List<Notification> findByUserIdAndIsRead(int userId, boolean isRead);

    // Search notifications by type 
    List<Notification> findByType(String type);

    // Counts unread messages for the notification badge
    long countByUserIdAndIsRead(int userId, boolean isRead);

    // Deletes a specific notification from the database
    void deleteByNotificationId(int notificationId);
}