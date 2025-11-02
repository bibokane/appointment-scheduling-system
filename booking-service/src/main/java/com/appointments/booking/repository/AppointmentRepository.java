package com.appointments.booking.repository;

import com.appointments.booking.model.Appointment;
import com.appointments.booking.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCustomerEmail(String customerEmail);
    List<Appointment> findByProviderEmail(String providerEmail);
    List<Appointment> findByStatus(AppointmentStatus status);
    List<Appointment> findByProviderEmailAndStartTimeBetween(
            String providerEmail, LocalDateTime start, LocalDateTime end);
}

