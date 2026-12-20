package com.medivanta.backend.prescription;

import java.time.Instant;
import java.util.UUID;

public record PrescriptionResponse(
        UUID id,
        UUID patientId,
        String doctorName,
        String medicationName,
        String dosage,
        String frequency,
        int durationDays,
        String instructions,
        Instant issuedAt
) {

    public static PrescriptionResponse from(Prescription prescription) {
        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getPatient().getId(),
                prescription.getDoctor().getFullName(),
                prescription.getMedicationName(),
                prescription.getDosage(),
                prescription.getFrequency(),
                prescription.getDurationDays(),
                prescription.getInstructions(),
                prescription.getIssuedAt()
        );
    }
}