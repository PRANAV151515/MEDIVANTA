package com.medivanta.backend.record;

import java.time.Instant;
import java.util.UUID;

public record MedicalRecordResponse(
        UUID id,
        UUID patientId,
        String recordType,
        String title,
        String description,
        String createdByName,
        Instant recordedAt
) {

    public static MedicalRecordResponse from(MedicalRecord record) {
        return new MedicalRecordResponse(
                record.getId(),
                record.getPatient().getId(),
                record.getRecordType(),
                record.getTitle(),
                record.getDescription(),
                record.getCreatedBy().getFullName(),
                record.getRecordedAt()
        );
    }
}
