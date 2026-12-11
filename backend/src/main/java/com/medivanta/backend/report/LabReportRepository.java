package com.medivanta.backend.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LabReportRepository extends JpaRepository<LabReport, UUID> {

    List<LabReport> findByPatientIdOrderByUploadedAtDesc(UUID patientId);
}