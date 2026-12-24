package com.medivanta.backend.assignment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DoctorPatientAssignmentRepository extends JpaRepository<DoctorPatientAssignment, UUID> {

    List<DoctorPatientAssignment> findByDoctorId(UUID doctorId);

    List<DoctorPatientAssignment> findByPatientId(UUID patientId);

    boolean existsByDoctorIdAndPatientId(UUID doctorId, UUID patientId);
}