package com.medivanta.backend.record;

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
public class MedicalRecordService {

    private final MedicalRecordRepository recordRepository;
    private final PatientProfileRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    @Transactional
    public MedicalRecordResponse addRecord(Authentication authentication,
                                           UUID patientId,
                                           MedicalRecordRequest request) {
        User doctor = findUser(authentication.getName());

        if (doctor.getRole() != Role.DOCTOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can add medical records");
        }

        PatientProfile patient = findPatient(patientId);

        if (!assignmentRepository.existsByDoctorIdAndPatientId(doctor.getId(), patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This patient is not assigned to you");
        }

        MedicalRecord record = new MedicalRecord();
        record.setPatient(patient);
        record.setCreatedBy(doctor);
        record.setRecordType(request.recordType());
        record.setTitle(request.title().trim());
        record.setDescription(request.description());

        MedicalRecord saved = recordRepository.save(record);

        auditService.log(authentication, "CREATE_MEDICAL_RECORD", "MEDICAL_RECORD", patientId);

        return MedicalRecordResponse.from(saved);
    }

    @Transactional
    public List<MedicalRecordResponse> listForPatient(Authentication authentication, UUID patientId) {
        User user = findUser(authentication.getName());
        PatientProfile patient = findPatient(patientId);

        boolean isOwner = patient.getUser().getId().equals(user.getId());
        boolean isAssignedDoctor = user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patientId);

        if (!isOwner && !isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to view these records");
        }

        auditService.log(authentication, "VIEW_MEDICAL_RECORDS", "MEDICAL_RECORD", patientId);

        return recordRepository.findByPatientIdOrderByRecordedAtDesc(patientId)
                .stream()
                .map(MedicalRecordResponse::from)
                .toList();
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private PatientProfile findPatient(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }
}