package com.hireconnect.notification.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * This class represents the 'Notification' table in our MySQL database.
 * It acts as a blueprint for every alert sent to a user (Candidate or Recruiter).
 */
@Entity
@Data // Lombok annotation to automatically generate Getters, Setters, and toString()
public class Notification {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int notificationId; // Unique ID for each alert, auto-incremented by the DB
    
    private int userId;         // The ID of the person receiving the notification
    
    private String type;       // Categorizes the alert
    
    private String recipientEmail;
    
    private String message;    // The actual text the user sees 
    
    private boolean isRead;    // Tracks status: 'false' for new/unread, 'true' once clicked
    
    private LocalDateTime createdAt; // Stores the exact date and time the alert was generated
}