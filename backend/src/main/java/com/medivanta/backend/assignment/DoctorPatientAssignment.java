package com.medivanta.backend.assignment;

import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "doctor_patient_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"doctor_id", "patient_id"})
)
@Getter
@Setter
public class DoctorPatientAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private User doctor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private PatientProfile patient;

    @Column(nullable = false, updatable = false)
    private Instant assignedAt = Instant.now();
}