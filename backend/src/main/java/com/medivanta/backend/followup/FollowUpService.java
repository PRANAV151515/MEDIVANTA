package com.medivanta.backend.followup;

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
public class FollowUpService {

    private final FollowUpRepository followUpRepository;
    private final PatientProfileRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    @Transactional
    public FollowUpResponse create(Authentication authentication,
                                   UUID patientId,
                                   FollowUpRequest request) {
        User doctor = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        if (!isAssignedDoctor(doctor, patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned doctor can create follow-ups for this patient");
        }

        FollowUp followUp = new FollowUp();
        followUp.setPatient(patient);
        followUp.setDoctor(doctor);
        followUp.setDueDate(request.dueDate());
        followUp.setNote(request.note().trim());

        FollowUp saved = followUpRepository.save(followUp);

        auditService.log(authentication, "CREATE_FOLLOW_UP", "FOLLOW_UP", patientId);

        return FollowUpResponse.from(saved);
    }

    @Transactional
    public List<FollowUpResponse> list(Authentication authentication, UUID patientId) {
        User user = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        boolean isOwner = patient.getUser().getId().equals(user.getId());

        if (!isOwner && !isAssignedDoctor(user, patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to view these follow-ups");
        }

        auditService.log(authentication, "VIEW_FOLLOW_UPS", "FOLLOW_UP", patientId);

        return followUpRepository.findByPatientIdOrderByDueDateAsc(patientId)
                .stream()
                .map(FollowUpResponse::from)
                .toList();
    }

    @Transactional
    public FollowUpResponse markDone(Authentication authentication, UUID followUpId) {
        User user = findUser(authentication);
        FollowUp followUp = findFollowUp(followUpId);
        UUID patientId = followUp.getPatient().getId();

        boolean isOwner = followUp.getPatient().getUser().getId().equals(user.getId());

        if (!isOwner && !isAssignedDoctor(user, patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to update this follow-up");
        }

        requirePending(followUp);

        followUp.setStatus(FollowUpStatus.DONE);
        FollowUp saved = followUpRepository.save(followUp);

        auditService.log(authentication, "COMPLETE_FOLLOW_UP", "FOLLOW_UP", patientId);

        return FollowUpResponse.from(saved);
    }

    @Transactional
    public FollowUpResponse cancel(Authentication authentication, UUID followUpId) {
        User user = findUser(authentication);
        FollowUp followUp = findFollowUp(followUpId);
        UUID patientId = followUp.getPatient().getId();

        if (!isAssignedDoctor(user, patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the assigned doctor can cancel a follow-up");
        }

        requirePending(followUp);

        followUp.setStatus(FollowUpStatus.CANCELLED);
        FollowUp saved = followUpRepository.save(followUp);

        auditService.log(authentication, "CANCEL_FOLLOW_UP", "FOLLOW_UP", patientId);

        return FollowUpResponse.from(saved);
    }

    private boolean isAssignedDoctor(User user, UUID patientId) {
        return user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patientId);
    }

    private void requirePending(FollowUp followUp) {
        if (followUp.getStatus() != FollowUpStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only pending follow-ups can be changed");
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

    private FollowUp findFollowUp(UUID followUpId) {
        return followUpRepository.findById(followUpId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Follow-up not found"));
    }
}