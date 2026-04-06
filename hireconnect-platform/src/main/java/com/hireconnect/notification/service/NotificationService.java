package com.hireconnect.notification.service;

import com.hireconnect.notification.entity.Notification;
import java.util.List;

/**
 * This interface defines the "Rules" for our notification system.
 * It lists all the actions a user (Candidate or Recruiter) can perform 
 * with their alerts.
 */
public interface NotificationService {
    
    // Creates a new notification in the database and triggers the email
    void sendNotification(Notification notification);
    
    // Changes the status of a single alert from 'Unread' to 'Read'
    void markAsRead(int id);
    
    // A bulk operation to clear all unread alerts for a specific user at once
    void markAllRead(int userId);
    
    // Fetches the entire history of alerts for a specific user to show on their dashboard
    List<Notification> getByUser(int userId);
    
    // Permanently removes an alert from the database
    void deleteNotification(int id);
    
    // The internal engine that actually talks to the Gmail server to send the mail
    void sendEmailAlert(String to, String subject, String body);
    
    // Add this line inside your NotificationService interface
    List<Notification> getByType(String type);
    
    // Returns the number of new alerts (used for the red badge icon on the bell)
    int getUnreadCount(int userId);
}