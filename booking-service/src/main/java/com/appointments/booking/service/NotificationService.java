package com.appointments.booking.service;

import com.appointments.booking.model.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.notification.exchange}")
    private String exchange;

    @Value("${app.notification.routing-key}")
    private String routingKey;

    public void sendAppointmentCreatedNotification(Appointment appointment) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "APPOINTMENT_CREATED");
        message.put("appointmentId", appointment.getId());
        message.put("customerEmail", appointment.getCustomerEmail());
        message.put("providerEmail", appointment.getProviderEmail());
        message.put("serviceType", appointment.getServiceType());
        message.put("startTime", appointment.getStartTime());
        message.put("endTime", appointment.getEndTime());
        message.put("status", appointment.getStatus());

        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        log.info("Sent appointment created notification: {}", appointment.getId());
    }

    public void sendAppointmentStatusUpdatedNotification(Appointment appointment) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "APPOINTMENT_STATUS_UPDATED");
        message.put("appointmentId", appointment.getId());
        message.put("customerEmail", appointment.getCustomerEmail());
        message.put("providerEmail", appointment.getProviderEmail());
        message.put("status", appointment.getStatus());

        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        log.info("Sent appointment status updated notification: {}", appointment.getId());
    }
}

