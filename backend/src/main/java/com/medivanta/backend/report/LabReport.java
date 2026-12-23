package com.medivanta.backend.report;

import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.medivanta.backend.security.EncryptedStringConverter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "lab_reports")
@Getter
@Setter
public class LabReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id", nullable = false)
    private User uploadedBy;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false, unique = true)
    private String storedFileName;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(columnDefinition = "TEXT")
    private String extractedText;

    @Column(nullable = false)
    private String status = "UPLOADED";

    @Column(nullable = false, updatable = false)
    private Instant uploadedAt = Instant.now();
}