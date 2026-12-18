package com.medivanta.backend.prediction;

import com.medivanta.backend.assignment.DoctorPatientAssignmentRepository;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.patient.PatientProfileRepository;
import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final UserRepository userRepository;
    private final PatientProfileRepository patientRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final MlClient mlClient;
    private final AuditService auditService;

    @Transactional
    public HeartRiskResponse estimateHeart(Authentication authentication,
                                           UUID patientId,
                                           HeartRiskRequest request) {
        checkAccess(authentication, patientId);

        HeartRiskResponse response = mlClient.predictHeart(request);

        auditService.log(authentication, "REQUEST_HEART_RISK_ESTIMATE", "PREDICTION", patientId);

        return response;
    }

    @Transactional
    public HeartRiskResponse estimateDiabetes(Authentication authentication,
                                              UUID patientId,
                                              DiabetesRiskRequest request) {
        checkAccess(authentication, patientId);

        HeartRiskResponse response = mlClient.predictDiabetes(request);

        auditService.log(authentication, "REQUEST_DIABETES_RISK_ESTIMATE", "PREDICTION", patientId);

        return response;
    }

    @Transactional
    public HeartRiskResponse estimateParkinsons(Authentication authentication,
                                                UUID patientId,
                                                ParkinsonsRiskRequest request) {
        checkDoctorAccess(authentication, patientId);

        HeartRiskResponse response = mlClient.predictParkinsons(request);

        auditService.log(authentication, "REQUEST_PARKINSONS_ESTIMATE", "PREDICTION", patientId);

        return response;
    }

    private void checkAccess(Authentication authentication, UUID patientId) {
        User user = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        boolean isOwner = patient.getUser().getId().equals(user.getId());
        boolean isAssignedDoctor = user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patientId);

        if (!isOwner && !isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to request estimates for this patient");
        }
    }

    private void checkDoctorAccess(Authentication authentication, UUID patientId) {
        User user = findUser(authentication);
        findPatient(patientId);

        boolean isAssignedDoctor = user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patientId);

        if (!isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned doctor can request this estimate");
        }
    }

    private User findUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private PatientProfile findPatient(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }
}