package com.hireconnect.notification.service;

import com.hireconnect.notification.entity.Notification;
import com.hireconnect.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

	@Autowired
    private NotificationRepository notifRepo;

    @Autowired
    private JavaMailSender emailSender; 

    @Override
    public void sendNotification(Notification notification) {
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);
        
        // Save to database as usual
        notifRepo.save(notification);
        
        // Grab the email directly from the request body
        String toEmail = notification.getRecipientEmail();
        
        // Send the alert
        sendEmailAlert(toEmail, notification.getType(), notification.getMessage());
    }

    @Override
    public void markAsRead(int id) {
        // 1. Find the notification OR throw a clear error if it's missing
        Notification n = notifRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Notification with ID " + id + " not found!"));

        n.setRead(true);
        notifRepo.save(n);
    }

    /*
     * This method handles a BULK update (updating many rows at once).
     * If the server crashes halfway through updating 10 notifications, 
     * @Transactional ensures that EITHER all 10 are marked read, 
     * OR none are. It prevents the database from getting stuck in a half-done state.
     */
    @Override
    @Transactional
    public void markAllRead(int userId) {
        List<Notification> unread = notifRepo.findByUserIdAndIsRead(userId, false);
        unread.forEach(n -> n.setRead(true));
        notifRepo.saveAll(unread);
    }

    @Override
    public List<Notification> getByUser(int userId) {
        return notifRepo.findByUserId(userId);
    }

    /*
     * Deleting records is a "write" operation that requires a verified connection 
     * to the database. Spring Data JPA requires a transaction to be active to 
     * safely execute a delete query. Without this, you might get a 
     * 'TransactionRequiredException'.
     */
    @Override
    @Transactional
    public void deleteNotification(int id) {
        notifRepo.deleteById(id);
    }

    @Override
    public void sendEmailAlert(String to, String subject, String body) {
        // This is the actual engine that connects to Gmail/SMTP to send the mail
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("HireConnect: " + subject);
        message.setText(body);
        emailSender.send(message);
    }
    
    @Override
    public List<Notification> getByType(String type) {
        // This calls the findByType method we already added to your Repository
        return notifRepo.findByType(type);
    }

    @Override
    public int getUnreadCount(int userId) {
        // Casting the 'long' count from JPA to 'int' to match your Resource requirement
        return (int) notifRepo.countByUserIdAndIsRead(userId, false);
    }
}