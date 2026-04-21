package com.hireconnect.notification.contoller;

import com.hireconnect.notification.entity.Notification;
import com.hireconnect.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * FIX 3 — CONTROLLER BASE PATH CORRECTED
 *
 * Problem:
 *   The controller was mapped to @RequestMapping("/notifications").
 *   The API Gateway routes all notification traffic from /api/notifications/** → this service.
 *   When a request arrives at the service with path /api/notifications/send, Spring could
 *   not match it against "/notifications/send" → HTTP 404 for every single endpoint.
 *
 * Fix:
 *   Changed base path from "/notifications" to "/api/notifications" to align with
 *   the gateway route predicate: Path=/api/notifications/**
 *
 * All endpoints remain identical — only the base path prefix changed.
 *
 * BASE URL (direct):    http://localhost:8086/api/notifications
 * BASE URL (via GW):    http://localhost:8080/api/notifications
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationResource {

    private final NotificationService notifService;

    public NotificationResource(NotificationService notifService) {
        this.notifService = notifService;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // POST /api/notifications/send
    // Creates a notification in DB and dispatches an email
    //
    // Postman: POST http://localhost:8080/api/notifications/send
    // Body (raw JSON):
    // {
    //   "userId": 1,
    //   "type": "Job Alert",
    //   "recipientEmail": "user@example.com",
    //   "message": "A new job matching your profile has been posted."
    // }
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/send")
    public ResponseEntity<String> send(@Valid @RequestBody Notification notify) {
        notifService.sendNotification(notify);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Notification saved and email dispatched successfully.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/notifications/user/{userId}
    // Returns all notifications for a specific user
    //
    // Postman: GET http://localhost:8080/api/notifications/user/1
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getByUser(@PathVariable int userId) {
        return ResponseEntity.ok(notifService.getByUser(userId));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATCH /api/notifications/read/{id}
    // Marks a single notification as read
    //
    // Postman: PATCH http://localhost:8080/api/notifications/read/1
    // ─────────────────────────────────────────────────────────────────────────
    @PatchMapping("/read/{id}")
    public ResponseEntity<String> markRead(@PathVariable int id) {
        notifService.markAsRead(id);
        return ResponseEntity.ok("Notification ID " + id + " marked as read.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATCH /api/notifications/read-all/{userId}
    // Marks ALL unread notifications for a user as read (bulk)
    //
    // Postman: PATCH http://localhost:8080/api/notifications/read-all/1
    // ─────────────────────────────────────────────────────────────────────────
    @PatchMapping("/read-all/{userId}")
    public ResponseEntity<String> markAllRead(@PathVariable int userId) {
        notifService.markAllRead(userId);
        return ResponseEntity.ok("All notifications for user " + userId + " marked as read.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/notifications/type/{type}
    // Filters notifications by category
    //
    // Postman: GET http://localhost:8080/api/notifications/type/Job%20Alert
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Notification>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(notifService.getByType(type));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE /api/notifications/delete/{id}
    // Permanently removes a notification from the database
    //
    // Postman: DELETE http://localhost:8080/api/notifications/delete/1
    // ─────────────────────────────────────────────────────────────────────────
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable int id) {
        notifService.deleteNotification(id);
        return ResponseEntity.ok("Notification ID " + id + " deleted successfully.");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET /api/notifications/unread-count/{userId}
    // Returns the unread notification count (drives the bell badge)
    //
    // Postman: GET http://localhost:8080/api/notifications/unread-count/1
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/unread-count/{userId}")
    public ResponseEntity<Long> getUnreadCount(@PathVariable int userId) {
        return ResponseEntity.ok(notifService.getUnreadCount(userId));
    }
}