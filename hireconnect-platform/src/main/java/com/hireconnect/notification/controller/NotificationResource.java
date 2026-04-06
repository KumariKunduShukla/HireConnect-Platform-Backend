package com.hireconnect.notification.controller;

import com.hireconnect.notification.entity.Notification;
import com.hireconnect.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationResource {

    @Autowired
    private NotificationService notifService;

    // Triggered when a new alert needs to be saved and emailed
    @PostMapping("/send")
    public ResponseEntity<String> send(@RequestBody Notification notify) {
        notifService.sendNotification(notify);
        return ResponseEntity.ok("Notification sent and Email dispatched.");
    }

    // Fetches the full notification history for a specific user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getByUser(@PathVariable int userId) {
        return ResponseEntity.ok(notifService.getByUser(userId));
    }

    // Updates a single notification's 'isRead' status to true
    @PatchMapping("/read/{id}")
    public ResponseEntity<String> markRead(@PathVariable int id) {
        notifService.markAsRead(id);
        return ResponseEntity.ok("Notification marked as read.");
    }
  
    // Bulk operation: Marks every notification for this user as read at once
    @PatchMapping("/read-all/{userId}")
    public ResponseEntity<String> markAllRead(@PathVariable int userId) {
        notifService.markAllRead(userId);
        return ResponseEntity.ok("All notifications for user " + userId + " marked as read.");
    }
    
 //  Filter notifications by type (e.g., Job Alert, Interview)
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Notification>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(notifService.getByType(type));

    }
    // Removes a specific notification from the database
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable int id) {
        notifService.deleteNotification(id);
        return ResponseEntity.ok("Notification deleted successfully.");
    }

    // Returns the number of unread alerts (for the notification bell icon)
    @GetMapping("/unread-count/{userId}")
    public ResponseEntity<Integer> getUnreadCount(@PathVariable int userId) {
        return ResponseEntity.ok(notifService.getUnreadCount(userId));
    }
}