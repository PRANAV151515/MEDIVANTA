package com.medivanta.backend.admin;

import java.time.Instant;
import java.util.UUID;

public final class AdminViews {

    private AdminViews() {
    }

    public record DoctorInfo(UUID id, String fullName, String email) {
    }

    public record PatientInfo(UUID id, String fullName, String email) {
    }

    public record AssignmentInfo(UUID id,
                                 UUID doctorId,
                                 String doctorName,
                                 UUID patientId,
                                 String patientName,
                                 Instant assignedAt) {
    }

    public record AuditEntry(UUID id,
                             String actorEmail,
                             String actorRole,
                             String action,
                             String resourceType,
                             UUID patientId,
                             Instant createdAt) {
    }
}