package com.medivanta.backend.admin;

import com.medivanta.backend.assignment.DoctorPatientAssignmentRepository;
import com.medivanta.backend.audit.AuditLogRepository;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.patient.PatientProfileRepository;
import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDirectoryService {

    private static final int MAX_AUDIT_LIMIT = 200;

    private final UserRepository userRepository;
    private final PatientProfileRepository patientRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;

    @Transactional
    public List<AdminViews.DoctorInfo> doctors(Authentication authentication) {
        auditService.log(authentication, "VIEW_DOCTOR_DIRECTORY", "USER", null);

        return userRepository.findByRoleOrderByFullNameAsc(Role.DOCTOR).stream()
                .map(u -> new AdminViews.DoctorInfo(u.getId(), u.getFullName(), u.getEmail()))
                .toList();
    }

    @Transactional
    public List<AdminViews.PatientInfo> patients(Authentication authentication) {
        auditService.log(authentication, "VIEW_PATIENT_DIRECTORY", "USER", null);

        return patientRepository.findAll().stream()
                .map(p -> new AdminViews.PatientInfo(
                        p.getId(), p.getUser().getFullName(), p.getUser().getEmail()))
                .sorted(Comparator.comparing(AdminViews.PatientInfo::fullName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Transactional
    public List<AdminViews.AssignmentInfo> assignments(Authentication authentication) {
        auditService.log(authentication, "VIEW_ASSIGNMENTS", "ASSIGNMENT", null);

        return assignmentRepository.findAll().stream()
                .map(a -> new AdminViews.AssignmentInfo(
                        a.getId(),
                        a.getDoctor().getId(),
                        a.getDoctor().getFullName(),
                        a.getPatient().getId(),
                        a.getPatient().getUser().getFullName(),
                        a.getAssignedAt()))
                .sorted(Comparator.comparing(AdminViews.AssignmentInfo::assignedAt).reversed())
                .toList();
    }

    @Transactional
    public List<AdminViews.AuditEntry> auditLogs(Authentication authentication, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, MAX_AUDIT_LIMIT));

        List<AdminViews.AuditEntry> entries = auditLogRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(0, safeLimit)).stream()
                .map(e -> new AdminViews.AuditEntry(
                        e.getId(),
                        e.getActorEmail(),
                        e.getActorRole(),
                        e.getAction(),
                        e.getResourceType(),
                        e.getPatientId(),
                        e.getCreatedAt()))
                .toList();

        auditService.log(authentication, "VIEW_AUDIT_LOG", "AUDIT", null);

        return entries;
    }
}
