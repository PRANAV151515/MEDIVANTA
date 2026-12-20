package com.medivanta.backend.prescription;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrescriptionRequest(

        @NotBlank(message = "Medication name is required")
        @Size(max = 200, message = "Medication name is too long")
        String medicationName,

        @NotBlank(message = "Dosage is required")
        @Size(max = 100, message = "Dosage is too long")
        String dosage,

        @NotBlank(message = "Frequency is required")
        @Size(max = 100, message = "Frequency is too long")
        String frequency,

        @NotNull(message = "Duration in days is required")
        @Min(value = 1, message = "Duration must be at least 1 day")
        @Max(value = 365, message = "Duration must be at most 365 days")
        Integer durationDays,

        @Size(max = 1000, message = "Instructions are too long")
        String instructions
) {
}