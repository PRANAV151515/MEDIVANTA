package com.medivanta.backend.audit;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String actorEmail;

    @Column(nullable = false, updatable = false)
    private String actorRole;

    @Column(nullable = false, updatable = false)
    private String action;

    @Column(updatable = false)
    private String resourceType;

    @Column(updatable = false)
    private UUID patientId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}