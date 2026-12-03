package com.medivanta.backend.doctor;

import com.medivanta.backend.assignment.DoctorPatientAssignmentRepository;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.patient.PatientProfileResponse;
import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorDashboardService {

    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    @Transactional
    public List<PatientProfileResponse> myPatients(Authentication authentication) {
        User doctor = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (doctor.getRole() != Role.DOCTOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors have a patient list");
        }

        auditService.log(authentication, "VIEW_PATIENT_LIST", "DOCTOR_DASHBOARD", null);

        return assignmentRepository.findByDoctorId(doctor.getId())
                .stream()
                .map(assignment -> PatientProfileResponse.from(assignment.getPatient()))
                .toList();
    }
}