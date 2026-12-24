package com.medivanta.backend.assignment;

import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.patient.PatientProfileRepository;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientDoctorsService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    @Transactional
    public List<DoctorSummary> myDoctors(Authentication authentication, UUID patientId) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        PatientProfile patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

        if (!patient.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own doctors");
        }

        auditService.log(authentication, "VIEW_MY_DOCTORS", "ASSIGNMENT", patientId);

        return assignmentRepository.findByPatientId(patientId).stream()
                .map(a -> new DoctorSummary(a.getDoctor().getId(), a.getDoctor().getFullName()))
                .toList();
    }
}