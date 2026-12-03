package com.medivanta.backend.record;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MedicalRecordRequest(

        @NotBlank(message = "Record type is required")
        @Pattern(regexp = "CONSULTATION|DIAGNOSIS|LAB_RESULT|NOTE",
                message = "Record type must be CONSULTATION, DIAGNOSIS, LAB_RESULT or NOTE")
        String recordType,

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title is too long")
        String title,

        @Size(max = 4000, message = "Description is too long")
        String description
) {
}