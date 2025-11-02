package com.appointments.booking.controller;

import com.appointments.booking.dto.AppointmentRequest;
import com.appointments.booking.dto.AppointmentResponse;
import com.appointments.booking.dto.AvailabilityRequest;
import com.appointments.booking.model.AppointmentStatus;
import com.appointments.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking", description = "Appointment Booking API")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create a new appointment")
    public ResponseEntity<AppointmentResponse> createAppointment(
            @RequestHeader("User-Email") String customerEmail,
            @Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.ok(bookingService.createAppointment(customerEmail, request));
    }

    @GetMapping("/customer/{email}")
    @Operation(summary = "Get all appointments for a customer")
    public ResponseEntity<List<AppointmentResponse>> getCustomerAppointments(@PathVariable String email) {
        return ResponseEntity.ok(bookingService.getCustomerAppointments(email));
    }

    @GetMapping("/provider/{email}")
    @Operation(summary = "Get all appointments for a provider")
    public ResponseEntity<List<AppointmentResponse>> getProviderAppointments(@PathVariable String email) {
        return ResponseEntity.ok(bookingService.getProviderAppointments(email));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update appointment status")
    public ResponseEntity<AppointmentResponse> updateAppointmentStatus(
            @PathVariable Long id,
            @RequestParam AppointmentStatus status) {
        return ResponseEntity.ok(bookingService.updateAppointmentStatus(id, status));
    }

    @GetMapping("/availability")
    @Operation(summary = "Check availability")
    public ResponseEntity<Boolean> checkAvailability(@Valid AvailabilityRequest request) {
        return ResponseEntity.ok(bookingService.isAvailable(
                request.getProviderEmail(), request.getStartTime(), request.getEndTime()));
    }
}

