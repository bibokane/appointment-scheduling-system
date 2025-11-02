package com.appointments.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AvailabilityRequest {
    @NotBlank(message = "Provider email is required")
    @Email(message = "Invalid provider email format")
    private String providerEmail;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
}

