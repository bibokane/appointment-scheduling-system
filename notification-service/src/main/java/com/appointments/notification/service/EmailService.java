package com.appointments.notification.service;

import com.appointments.notification.exception.EmailSendingException;
import com.appointments.notification.model.Notification;
import com.appointments.notification.model.NotificationType;
import com.appointments.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendEmail(String to, String subject, String message) {
        try {
            SimpleMailMessage email = createEmailMessage(to, subject, message);
            mailSender.send(email);

            saveNotification(to, subject, message, true);
            log.info("Email sent successfully to: {}", to);
        } catch (MailException e) {
            log.error("Failed to send email to: {}", to, e);
            saveNotification(to, subject, message, false);
            throw new EmailSendingException("Failed to send email to: " + to, e);
        }
    }

    private SimpleMailMessage createEmailMessage(String to, String subject, String message) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(fromEmail);
        email.setTo(to);
        email.setSubject(subject);
        email.setText(message);
        return email;
    }

    private void saveNotification(String to, String subject, String message, boolean sent) {
        Notification notification = new Notification();
        notification.setRecipientEmail(to);
        notification.setSubject(subject);
        notification.setMessage(message);
        notification.setType(NotificationType.EMAIL);
        notification.setSent(sent);
        
        if (sent) {
            notification.setSentAt(LocalDateTime.now());
        }
        
        notificationRepository.save(notification);
    }
}

