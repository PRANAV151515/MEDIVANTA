package com.medivanta.backend.record;

import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.medivanta.backend.security.EncryptedStringConverter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "medical_records")
@Getter
@Setter
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    private String recordType;

    @Column(nullable = false)
    private String title;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant recordedAt = Instant.now();
}