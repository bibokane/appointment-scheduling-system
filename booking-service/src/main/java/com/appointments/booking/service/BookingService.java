package com.appointments.booking.service;

import com.appointments.booking.dto.AppointmentRequest;
import com.appointments.booking.dto.AppointmentResponse;
import com.appointments.booking.dto.AvailabilityRequest;
import com.appointments.booking.exception.AppointmentNotAvailableException;
import com.appointments.booking.exception.AppointmentNotFoundException;
import com.appointments.booking.model.Appointment;
import com.appointments.booking.model.AppointmentStatus;
import com.appointments.booking.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    @Transactional
    public AppointmentResponse createAppointment(String customerEmail, AppointmentRequest request) {
        log.debug("Creating appointment for customer: {} with provider: {}", customerEmail, request.getProviderEmail());
        
        // Check availability
        if (!isAvailable(request.getProviderEmail(), request.getStartTime(), request.getEndTime())) {
            log.warn("Time slot not available for provider: {} from {} to {}", 
                    request.getProviderEmail(), request.getStartTime(), request.getEndTime());
            throw new AppointmentNotAvailableException("Time slot is not available");
        }

        Appointment appointment = new Appointment();
        appointment.setCustomerEmail(customerEmail);
        appointment.setProviderEmail(request.getProviderEmail());
        appointment.setServiceType(request.getServiceType());
        appointment.setStartTime(request.getStartTime());
        appointment.setEndTime(request.getEndTime());
        appointment.setNotes(request.getNotes());
        appointment.setStatus(AppointmentStatus.PENDING);

        appointment = appointmentRepository.save(appointment);
        log.info("Appointment created successfully with id: {} for customer: {}", appointment.getId(), customerEmail);

        // Send notification
        notificationService.sendAppointmentCreatedNotification(appointment);

        return mapToResponse(appointment);
    }

    public List<AppointmentResponse> getCustomerAppointments(String customerEmail) {
        return appointmentRepository.findByCustomerEmail(customerEmail).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getProviderAppointments(String providerEmail) {
        return appointmentRepository.findByProviderEmail(providerEmail).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(Long id, AppointmentStatus status) {
        log.debug("Updating appointment status for id: {} to status: {}", id, status);
        
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Appointment not found with id: {}", id);
                    return new AppointmentNotFoundException(id);
                });

        appointment.setStatus(status);
        appointment.setUpdatedAt(LocalDateTime.now());

        appointment = appointmentRepository.save(appointment);
        log.info("Appointment status updated successfully for id: {} to status: {}", id, status);

        // Send notification
        notificationService.sendAppointmentStatusUpdatedNotification(appointment);

        return mapToResponse(appointment);
    }

    public List<LocalDateTime> getAvailableSlots(AvailabilityRequest request) {
        // This is a simplified implementation
        // In a real scenario, you would have provider schedules and business rules
        return List.of(); // Placeholder
    }

    public boolean isAvailable(String providerEmail, LocalDateTime startTime, LocalDateTime endTime) {
        List<Appointment> conflicting = appointmentRepository
                .findByProviderEmailAndStartTimeBetween(providerEmail, startTime, endTime);

        boolean available = conflicting.isEmpty();
        log.debug("Availability check for provider: {} from {} to {}: {}", 
                providerEmail, startTime, endTime, available ? "available" : "not available");
        
        return available;
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .customerEmail(appointment.getCustomerEmail())
                .providerEmail(appointment.getProviderEmail())
                .serviceType(appointment.getServiceType())
                .startTime(appointment.getStartTime())
                .endTime(appointment.getEndTime())
                .notes(appointment.getNotes())
                .status(appointment.getStatus())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }
}

