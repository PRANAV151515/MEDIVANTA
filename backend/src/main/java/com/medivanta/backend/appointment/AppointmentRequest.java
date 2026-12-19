package com.medivanta.backend.appointment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record AppointmentRequest(

        @NotNull(message = "Doctor id is required")
        UUID doctorId,

        @NotNull(message = "Appointment time is required")
        @Future(message = "Appointment time must be in the future")
        Instant scheduledAt,

        @Size(max = 500, message = "Reason is too long")
        String reason
) {
}