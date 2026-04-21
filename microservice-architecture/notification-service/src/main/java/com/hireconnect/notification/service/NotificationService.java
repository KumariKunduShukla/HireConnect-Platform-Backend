package com.hireconnect.notification.service;

import com.hireconnect.notification.entity.Notification;
import java.util.List;

/**
 * STEP 5 — SERVICE INTERFACE (The Contract)
 *
 * This interface defines WHAT the notification system can do.
 * NotificationServiceImpl defines HOW it does it.
 *
 * This separation means you can swap the implementation (e.g., use RabbitMQ instead
 * of direct email) without touching any controller code.
 *
 * Fix applied:
 * ✅ getUnreadCount returns long (not int) — JPA's countBy returns long.
 *    Casting to int silently overflows at 2.1 billion rows. long is safe.
 */
public interface NotificationService {

    // Save the notification to DB and send the email alert
    void sendNotification(Notification notification);

    // Mark a single notification as read
    void markAsRead(int id);

    // Mark ALL unread notifications for a user as read (bulk operation)
    void markAllRead(int userId);

    // Get every notification for a user (for the notification history page)
    List<Notification> getByUser(int userId);

    // Permanently delete a notification from the database
    void deleteNotification(int id);

    // The email engine — talks directly to Gmail SMTP
    void sendEmailAlert(String to, String subject, String body);

    // Filter notifications by category (e.g., "Job Alert", "Interview")
    List<Notification> getByType(String type);

    // ✅ Returns long — safe for any row count (int overflows at ~2.1 billion)
    long getUnreadCount(int userId);
}