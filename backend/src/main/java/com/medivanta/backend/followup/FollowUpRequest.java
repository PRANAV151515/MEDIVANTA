package com.medivanta.backend.followup;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record FollowUpRequest(

        @NotNull(message = "Due date is required")
        @FutureOrPresent(message = "Due date cannot be in the past")
        LocalDate dueDate,

        @NotBlank(message = "Note is required")
        @Size(max = 500, message = "Note is too long")
        String note
) {
}