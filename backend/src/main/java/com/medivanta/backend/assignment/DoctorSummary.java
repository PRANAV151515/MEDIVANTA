package com.medivanta.backend.assignment;

import java.util.UUID;

public record DoctorSummary(
        UUID id,
        String fullName
) {
}
