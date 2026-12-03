package com.medivanta.backend.admin;

import com.medivanta.backend.assignment.DoctorPatientAssignment;
import com.medivanta.backend.assignment.DoctorPatientAssignmentRepository;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.auth.UserResponse;
import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.patient.PatientProfileRepository;
import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Transactional
    public UserResponse createDoctor(Authentication authentication, CreateDoctorRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User doctor = new User();
        doctor.setFullName(request.fullName().trim());
        doctor.setEmail(email);
        doctor.setPassword(passwordEncoder.encode(request.password()));
        doctor.setRole(Role.DOCTOR);

        User saved = userRepository.save(doctor);

        auditService.log(authentication, "CREATE_DOCTOR", "USER", null);

        return UserResponse.from(saved);
    }

    @Transactional
    public Map<String, UUID> assignPatient(Authentication authentication, AssignmentRequest request) {
        User doctor = userRepository.findById(request.doctorId())
                .filter(u -> u.getRole() == Role.DOCTOR)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        PatientProfile patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

        if (assignmentRepository.existsByDoctorIdAndPatientId(doctor.getId(), patient.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient is already assigned to this doctor");
        }

        DoctorPatientAssignment assignment = new DoctorPatientAssignment();
        assignment.setDoctor(doctor);
        assignment.setPatient(patient);
        assignmentRepository.save(assignment);

        auditService.log(authentication, "ASSIGN_DOCTOR_TO_PATIENT", "ASSIGNMENT", patient.getId());

        return Map.of("doctorId", doctor.getId(), "patientId", patient.getId());
    }
}