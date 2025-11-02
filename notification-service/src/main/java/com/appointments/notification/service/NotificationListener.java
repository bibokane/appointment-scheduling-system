package com.appointments.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final EmailService emailService;

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleNotification(Map<String, Object> message) {
        log.info("Received notification message: {}", message);

        String type = (String) message.get("type");
        String customerEmail = (String) message.get("customerEmail");
        String providerEmail = (String) message.get("providerEmail");
        Object status = message.get("status");

        if ("APPOINTMENT_CREATED".equals(type)) {
            sendAppointmentCreatedNotifications(customerEmail, providerEmail, message);
        } else if ("APPOINTMENT_STATUS_UPDATED".equals(type)) {
            sendAppointmentStatusUpdatedNotifications(customerEmail, providerEmail, status, message);
        }
    }

    private void sendAppointmentCreatedNotifications(String customerEmail, String providerEmail, Map<String, Object> message) {
        // Notify customer
        String customerSubject = "Appointment Confirmed";
        String customerMessage = String.format(
                "Dear Customer,\n\nYour appointment has been confirmed.\n\n" +
                "Service: %s\n" +
                "Start Time: %s\n" +
                "End Time: %s\n\n" +
                "Thank you for using our service!",
                message.get("serviceType"),
                message.get("startTime"),
                message.get("endTime")
        );
        emailService.sendEmail(customerEmail, customerSubject, customerMessage);

        // Notify provider
        String providerSubject = "New Appointment Request";
        String providerMessage = String.format(
                "Dear Provider,\n\nYou have received a new appointment request.\n\n" +
                "Customer: %s\n" +
                "Service: %s\n" +
                "Start Time: %s\n" +
                "End Time: %s\n\n" +
                "Please confirm or update the appointment status.",
                customerEmail,
                message.get("serviceType"),
                message.get("startTime"),
                message.get("endTime")
        );
        emailService.sendEmail(providerEmail, providerSubject, providerMessage);
    }

    private void sendAppointmentStatusUpdatedNotifications(String customerEmail, String providerEmail, Object status, Map<String, Object> message) {
        String customerSubject = "Appointment Status Updated";
        String customerMessage = String.format(
                "Dear Customer,\n\nYour appointment status has been updated to: %s\n\n" +
                "Thank you for using our service!",
                status
        );
        emailService.sendEmail(customerEmail, customerSubject, customerMessage);
    }
}

