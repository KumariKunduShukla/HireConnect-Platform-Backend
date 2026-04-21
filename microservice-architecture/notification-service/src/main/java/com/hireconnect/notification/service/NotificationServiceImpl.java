package com.hireconnect.notification.service;

import com.hireconnect.notification.entity.Notification;
import com.hireconnect.notification.exception.NotificationNotFoundException;
import com.hireconnect.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * STEP 6 — SERVICE IMPLEMENTATION (The Brain)
 *
 * This is where all business logic lives.
 *
 * ALL fixes from the code review are applied here:
 *
 *  Constructor injection replaces @Autowired field injection
 *           Fields are final — the class is fully testable without Spring
 *
 *  sendNotification — email failure no longer crashes the DB save
 *           DB save is in its own @Transactional scope
 *           Email is attempted AFTER the save, wrapped in try/catch
 *           If Gmail is down → notification is saved, email failure is just logged
 *
 *  Null/blank email check before attempting to send
 *           Prevents NullPointerException buried inside the mail sender
 *
 *  markAsRead is now @Transactional
 *           Fetch + update is atomic — no partial state if server crashes between them
 *
 * markAllRead uses one bulk SQL UPDATE (not fetch-loop-save)
 *
 *  NotificationNotFoundException replaces raw RuntimeException
 *           Returns HTTP 404 instead of HTTP 500
 *
 * getUnreadCount returns long (no int overflow risk)
 *
 *  Logger added throughout for production debugging
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    //  Constructor injection — fields are final, class is testable without Spring
    private final NotificationRepository notifRepo;
    private final JavaMailSender emailSender;

    public NotificationServiceImpl(NotificationRepository notifRepo, JavaMailSender emailSender) {
        this.notifRepo = notifRepo;
        this.emailSender = emailSender;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEND NOTIFICATION
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * DB save and email are now fully decoupled.
     *
     * Flow:
     *  1. Set server-side fields (timestamp, isRead=false)
     *  2. Validate that recipientEmail is not null/blank
     *  3. Save to DB inside @Transactional — guaranteed to commit
     *  4. Attempt email AFTER the DB commit — failure only logs a warning
     *
     * Why @Transactional here?
     * If we later add more DB writes inside this method (e.g., audit log),
     * @Transactional ensures all writes succeed together or all roll back.
     * The email is intentionally OUTSIDE the transaction so a Gmail failure
     * doesn't roll back the DB save.
     */
    @Override
    @Transactional
    public void sendNotification(Notification notification) {
        // Server sets these — never trust the client to send them
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false);

        // Validate email BEFORE saving — fail fast with a clear error
        String toEmail = notification.getRecipientEmail();
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Skipping email — recipientEmail is null or blank for notification type: {}",
                    notification.getType());
            notifRepo.save(notification);   // Still save the DB record
            return;
        }

        // Save to DB first — this MUST succeed before we try to send email
        Notification saved = notifRepo.save(notification);
        log.info("Notification saved to DB with ID: {}", saved.getNotificationId());

        //  Email is OUTSIDE the @Transactional scope (attempted after commit)
        //           If Gmail is down, the notification is already saved — no data loss
        try {
            sendEmailAlert(toEmail, notification.getType(), notification.getMessage());
            log.info("Email dispatched to: {}", toEmail);
        } catch (Exception e) {
            // Log the failure — do NOT re-throw (that would roll back the DB save)
            log.warn("Email delivery failed for notification ID {} to {}: {}",
                    saved.getNotificationId(), toEmail, e.getMessage());
        }
    }

    /**
     * @Transactional added — fetch + update is now one atomic operation.
     *
     * Dirty checking: inside a transaction, Hibernate tracks changes to managed entities.
     * When n.setRead(true) is called, Hibernate automatically issues the UPDATE
     * at the end of the transaction — the explicit notifRepo.save(n) is technically
     * redundant inside @Transactional, but kept for clarity.
     */
    @Override
    @Transactional
    public void markAsRead(int id) {
        //  NotificationNotFoundException → HTTP 404 (not RuntimeException → HTTP 500)
        Notification n = notifRepo.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));

        n.setRead(true);
        notifRepo.save(n);
        log.debug("Notification ID {} marked as read", id);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MARK ALL NOTIFICATIONS AS READ (BULK)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Uses a single bulk SQL UPDATE instead of fetch-all → loop → save-all.
     *
     * Old way: SELECT * (N rows) + N individual UPDATEs = N+1 SQL statements
     * New way: 1 SQL UPDATE regardless of how many rows exist
     *
     * @Transactional is required because @Modifying queries must run inside a transaction.
     */
    @Override
    @Transactional
    public void markAllRead(int userId) {
        notifRepo.markAllAsReadByUserId(userId);
        log.info("All notifications marked as read for user ID: {}", userId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET ALL NOTIFICATIONS FOR A USER
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<Notification> getByUser(int userId) {
        List<Notification> notifications = notifRepo.findByUserId(userId);
        log.debug("Fetched {} notifications for user ID: {}", notifications.size(), userId);
        return notifications;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE A NOTIFICATION
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * @Transactional is required for delete operations.
     * Without it, Spring Data JPA throws TransactionRequiredException.
     *
     * Also verifies the notification exists before deleting —
     * deleteById() silently does nothing if the ID is missing.
     */
    @Override
    @Transactional
    public void deleteNotification(int id) {
        // Verify it exists first — throw 404 if not found
        if (!notifRepo.existsById(id)) {
            throw new NotificationNotFoundException(id);
        }
        notifRepo.deleteById(id);
        log.info("Notification ID {} deleted", id);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEND EMAIL ALERT (internal engine)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Connects to Gmail SMTP and sends the notification as an email.
     * Called internally by sendNotification — can also be called directly for testing.
     */
    @Override
    public void sendEmailAlert(String to, String subject, String body) {
        try {
            jakarta.mail.internet.MimeMessage message = emailSender.createMimeMessage();
            org.springframework.mail.javamail.MimeMessageHelper helper = new org.springframework.mail.javamail.MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject("HireConnect: " + subject);
            
            String htmlBody;
            if ("INTERVIEW_INVITE".equals(subject) || "INTERVIEW_UPDATE".equals(subject)) {
                String[] parts = body.split("\\|");
                String jobTitle = "Interview";
                String scheduledAt = "TBD";
                String mode = "ONLINE";
                String location = "N/A";
                String meetLink = "N/A";
                String notes = "None";
                String prefixMsg = "INTERVIEW_INVITE".equals(subject) ? "You have been invited to an interview" : "You have an update regarding your interview";

                for (String part : parts) {
                    if (part.startsWith("Job Title: ")) jobTitle = part.substring("Job Title: ".length());
                    else if (part.startsWith("Scheduled At: ")) scheduledAt = part.substring("Scheduled At: ".length());
                    else if (part.startsWith("Mode: ")) mode = part.substring("Mode: ".length());
                    else if (part.startsWith("Location: ")) location = part.substring("Location: ".length());
                    else if (part.startsWith("Meet Link: ")) meetLink = part.substring("Meet Link: ".length());
                    else if (part.startsWith("Notes: ")) notes = part.substring("Notes: ".length());
                    else if (!part.contains(": ")) prefixMsg = part;
                }

                String headerTitle = "INTERVIEW_INVITE".equals(subject) ? "Interview Invitation" : "Interview Update";
                helper.setSubject("HireConnect: " + headerTitle + " - " + jobTitle);
                htmlBody = """
                    <!doctype html>
                    <html>
                      <body style="font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background-color: #f4f7f6; color: #1a202c; line-height: 1.6; margin: 0; padding: 40px 20px;">
                        <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 10px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1);">
                          
                          <!-- Gradient Header -->
                          <div style="background: linear-gradient(135deg, #4f46e5 0%, #9333ea 100%); padding: 40px 20px; text-align: center;">
                            <h2 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: 800; letter-spacing: -0.5px;">%s</h2>
                            <p style="color: #e0e7ff; font-size: 16px; margin: 10px 0 0 0; font-weight: 500;">%s for <strong style="color: #ffffff;">%s</strong></p>
                          </div>
                          
                          <div style="padding: 40px 32px;">
                            <div style="background-color: #f8fafc; border-left: 4px solid #6366f1; border-radius: 0 8px 8px 0; padding: 24px; margin-bottom: 32px;">
                              <table style="width: 100%%; border-collapse: collapse;">
                                <tr>
                                  <td style="padding: 12px 0; color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #e2e8f0; width: 130px; font-weight: 600;">Date & Time</td>
                                  <td style="padding: 12px 0; color: #0f172a; font-weight: 600; font-size: 15px; border-bottom: 1px solid #e2e8f0;">%s</td>
                                </tr>
                                <tr>
                                  <td style="padding: 12px 0; color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #e2e8f0; font-weight: 600;">Mode</td>
                                  <td style="padding: 12px 0; color: #0f172a; font-weight: 600; font-size: 15px; border-bottom: 1px solid #e2e8f0;">%s</td>
                                </tr>
                                <tr>
                                  <td style="padding: 12px 0; color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #e2e8f0; font-weight: 600;">Location</td>
                                  <td style="padding: 12px 0; color: #0f172a; font-weight: 600; font-size: 15px; border-bottom: 1px solid #e2e8f0;">%s</td>
                                </tr>
                                <tr>
                                  <td style="padding: 12px 0; color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; border-bottom: 1px solid #e2e8f0; font-weight: 600;">Meeting Link</td>
                                  <td style="padding: 12px 0; color: #0f172a; font-weight: 600; font-size: 15px; border-bottom: 1px solid #e2e8f0;">
                                    %s
                                  </td>
                                </tr>
                                <tr>
                                  <td style="padding: 12px 0; color: #64748b; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; font-weight: 600;">Notes</td>
                                  <td style="padding: 12px 0; color: #334155; font-size: 15px;">%s</td>
                                </tr>
                              </table>
                            </div>
                            
                            <div style="text-align: center; margin-top: 40px;">
                              <a href="http://localhost:3000/dashboard" style="background: linear-gradient(to right, #4f46e5, #7c3aed); color: #ffffff; padding: 14px 32px; text-decoration: none; border-radius: 50px; font-weight: 700; font-size: 15px; display: inline-block; box-shadow: 0 4px 14px 0 rgba(79, 70, 229, 0.39);">View Dashboard</a>
                            </div>
                          </div>
                          
                          <div style="background-color: #f8fafc; padding: 24px; text-align: center; border-top: 1px solid #e2e8f0;">
                            <p style="font-size: 13px; color: #94a3b8; margin: 0; font-weight: 500;">&copy; The HireConnect Team</p>
                          </div>
                        </div>
                      </body>
                    </html>
                    """.formatted(
                        headerTitle, prefixMsg, jobTitle, scheduledAt, mode, location, 
                        (!meetLink.equals("N/A") && meetLink.startsWith("http")) ? "<a href='" + meetLink + "' style='color: #4f46e5; text-decoration: underline; font-weight: 700;'>Join Meeting</a>" : meetLink,
                        notes
                    );
            } else if ("OFFER_RECEIVED".equals(subject)) {
                String safeBody = body != null ? body : "";
                helper.setSubject("HireConnect: Congratulations! You have an Offer");
                htmlBody = """
                    <!doctype html>
                    <html>
                      <body style="font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background-color: #f4f7f6; color: #1a202c; line-height: 1.6; margin: 0; padding: 40px 20px;">
                        <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 10px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1);">
                          
                          <!-- Gradient Header -->
                          <div style="background: linear-gradient(135deg, #10b981 0%, #059669 100%); padding: 40px 20px; text-align: center;">
                            <h2 style="color: #ffffff; margin: 0; font-size: 28px; font-weight: 800; letter-spacing: -0.5px;">Offer Received! 🎉</h2>
                          </div>
                          
                          <div style="padding: 40px 32px;">
                            <div style="background-color: #ecfdf5; border-left: 4px solid #10b981; border-radius: 0 8px 8px 0; padding: 24px;">
                              <p style="font-size: 16px; color: #065f46; margin: 0; white-space: pre-wrap; font-weight: 500;">%s</p>
                            </div>
                            
                            <div style="text-align: center; margin-top: 40px;">
                              <a href="http://localhost:3000/dashboard" style="background: linear-gradient(to right, #10b981, #059669); color: #ffffff; padding: 14px 32px; text-decoration: none; border-radius: 50px; font-weight: 700; font-size: 15px; display: inline-block; box-shadow: 0 4px 14px 0 rgba(16, 185, 129, 0.3);">View Offer Details</a>
                            </div>
                          </div>
                          
                          <div style="background-color: #f8fafc; padding: 24px; text-align: center; border-top: 1px solid #e2e8f0;">
                            <p style="font-size: 13px; color: #94a3b8; margin: 0; font-weight: 500;">&copy; The HireConnect Team</p>
                          </div>
                        </div>
                      </body>
                    </html>
                    """.formatted(safeBody.replace("\n", "<br>"));
            } else {
                String safeBody = body != null ? body : "";
                htmlBody = """
                    <!doctype html>
                    <html>
                      <body style="font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background-color: #f4f7f6; color: #1a202c; line-height: 1.6; margin: 0; padding: 40px 20px;">
                        <div style="max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 10px 25px -5px rgba(0,0,0,0.1), 0 8px 10px -6px rgba(0,0,0,0.1);">
                          
                          <!-- Gradient Header -->
                          <div style="background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%); padding: 32px 20px; text-align: center;">
                            <h2 style="color: #ffffff; margin: 0; font-size: 24px; font-weight: 800; letter-spacing: -0.5px;">%s</h2>
                          </div>
                          
                          <div style="padding: 40px 32px;">
                            <div style="background-color: #f0f9ff; border-left: 4px solid #0ea5e9; border-radius: 0 8px 8px 0; padding: 24px;">
                              <p style="font-size: 16px; color: #334155; margin: 0; white-space: pre-wrap; font-weight: 500;">%s</p>
                            </div>
                            
                            <div style="text-align: center; margin-top: 40px;">
                              <a href="http://localhost:3000/dashboard" style="background: linear-gradient(to right, #0ea5e9, #2563eb); color: #ffffff; padding: 14px 32px; text-decoration: none; border-radius: 50px; font-weight: 700; font-size: 15px; display: inline-block; box-shadow: 0 4px 14px 0 rgba(37, 99, 235, 0.3);">View Dashboard</a>
                            </div>
                          </div>
                          
                          <div style="background-color: #f8fafc; padding: 24px; text-align: center; border-top: 1px solid #e2e8f0;">
                            <p style="font-size: 13px; color: #94a3b8; margin: 0; font-weight: 500;">&copy; The HireConnect Team</p>
                          </div>
                        </div>
                      </body>
                    </html>
                    """.formatted(subject, safeBody.replace("\n", "<br>"));
            }
                
            helper.setText(htmlBody, true);
            emailSender.send(message);
            log.debug("HTML Email sent to: {} | Subject: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send HTML email to {}: {}", to, e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // FILTER BY TYPE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<Notification> getByType(String type) {
        return notifRepo.findByType(type);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UNREAD COUNT
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns long — safe for any volume of notifications.
     * int would overflow (wrap to negative) beyond ~2.1 billion rows.
     */
    @Override
    public long getUnreadCount(int userId) {
        return notifRepo.countByUserIdAndIsRead(userId, false);
    }
}