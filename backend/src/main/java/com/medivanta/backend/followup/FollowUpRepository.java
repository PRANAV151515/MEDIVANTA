package com.medivanta.backend.followup;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FollowUpRepository extends JpaRepository<FollowUp, UUID> {

    List<FollowUp> findByPatientIdOrderByDueDateAsc(UUID patientId);
}