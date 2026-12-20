package com.medivanta.backend.followup;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record FollowUpResponse(
        UUID id,
        UUID patientId,
        String doctorName,
        LocalDate dueDate,
        String note,
        FollowUpStatus status,
        Instant createdAt
) {

    public static FollowUpResponse from(FollowUp followUp) {
        return new FollowUpResponse(
                followUp.getId(),
                followUp.getPatient().getId(),
                followUp.getDoctor().getFullName(),
                followUp.getDueDate(),
                followUp.getNote(),
                followUp.getStatus(),
                followUp.getCreatedAt()
        );
    }
}
