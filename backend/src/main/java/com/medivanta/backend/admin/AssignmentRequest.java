package com.medivanta.backend.admin;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignmentRequest(

        @NotNull(message = "Doctor id is required")
        UUID doctorId,

        @NotNull(message = "Patient id is required")
        UUID patientId
) {
}