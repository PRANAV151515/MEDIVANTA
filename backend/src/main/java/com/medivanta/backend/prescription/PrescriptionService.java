package com.medivanta.backend.prescription;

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

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientProfileRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    @Transactional
    public PrescriptionResponse write(Authentication authentication,
                                      UUID patientId,
                                      PrescriptionRequest request) {
        User doctor = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        boolean isAssignedDoctor = doctor.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(doctor.getId(), patientId);

        if (!isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned doctor can write prescriptions for this patient");
        }

        Prescription prescription = new Prescription();
        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setMedicationName(request.medicationName().trim());
        prescription.setDosage(request.dosage().trim());
        prescription.setFrequency(request.frequency().trim());
        prescription.setDurationDays(request.durationDays());
        prescription.setInstructions(request.instructions());

        Prescription saved = prescriptionRepository.save(prescription);

        auditService.log(authentication, "WRITE_PRESCRIPTION", "PRESCRIPTION", patientId);

        return PrescriptionResponse.from(saved);
    }

    @Transactional
    public List<PrescriptionResponse> list(Authentication authentication, UUID patientId) {
        User user = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        boolean isOwner = patient.getUser().getId().equals(user.getId());
        boolean isAssignedDoctor = user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patientId);

        if (!isOwner && !isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to view these prescriptions");
        }

        auditService.log(authentication, "VIEW_PRESCRIPTIONS", "PRESCRIPTION", patientId);

        return prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patientId)
                .stream()
                .map(PrescriptionResponse::from)
                .toList();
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