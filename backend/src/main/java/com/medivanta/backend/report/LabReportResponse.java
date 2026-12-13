package com.medivanta.backend.report;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LabReportResponse(
        UUID id,
        UUID patientId,
        String originalFileName,
        long sizeBytes,
        String status,
        String uploadedByName,
        Instant uploadedAt,
        boolean textExtracted,
        String summary,
        List<ExplainedFinding> findings,
        String disclaimer
) {

    private static final String DISCLAIMER =
            "For education and research only. This is not a medical diagnosis. "
                    + "Reference ranges are general; please consult a doctor.";

    public static LabReportResponse from(LabReport report,
                                         List<ExplainedFinding> findings,
                                         String summary) {
        boolean hasText = report.getExtractedText() != null && !report.getExtractedText().isBlank();

        return new LabReportResponse(
                report.getId(),
                report.getPatient().getId(),
                report.getOriginalFileName(),
                report.getSizeBytes(),
                report.getStatus(),
                report.getUploadedBy().getFullName(),
                report.getUploadedAt(),
                hasText,
                summary,
                findings,
                DISCLAIMER
        );
    }
}