package com.medivanta.backend.appointment;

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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final long SLOT_MINUTES = 30;
    private static final List<AppointmentStatus> ACTIVE =
            List.of(AppointmentStatus.REQUESTED, AppointmentStatus.CONFIRMED);

    private final AppointmentRepository appointmentRepository;
    private final PatientProfileRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    @Transactional
    public AppointmentResponse book(Authentication authentication,
                                    UUID patientId,
                                    AppointmentRequest request) {
        User user = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        if (!patient.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only book appointments for yourself");
        }

        User doctor = userRepository.findById(request.doctorId())
                .filter(u -> u.getRole() == Role.DOCTOR)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        if (!assignmentRepository.existsByDoctorIdAndPatientId(doctor.getId(), patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This doctor is not assigned to you");
        }

        Instant windowStart = request.scheduledAt().minus(SLOT_MINUTES, ChronoUnit.MINUTES);
        Instant windowEnd = request.scheduledAt().plus(SLOT_MINUTES, ChronoUnit.MINUTES);

        if (appointmentRepository.countOverlapping(doctor.getId(), ACTIVE, windowStart, windowEnd) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The doctor is not available at that time");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setScheduledAt(request.scheduledAt());
        appointment.setDurationMinutes((int) SLOT_MINUTES);
        appointment.setReason(request.reason());

        Appointment saved = appointmentRepository.save(appointment);

        auditService.log(authentication, "BOOK_APPOINTMENT", "APPOINTMENT", patientId);

        return AppointmentResponse.from(saved);
    }

    @Transactional
    public AppointmentResponse confirm(Authentication authentication, UUID appointmentId) {
        User user = findUser(authentication);
        Appointment appointment = findAppointment(appointmentId);

        requireDoctorOf(appointment, user);
        requireStatus(appointment, List.of(AppointmentStatus.REQUESTED),
                "Only requested appointments can be confirmed");

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        Appointment saved = appointmentRepository.save(appointment);

        auditService.log(authentication, "CONFIRM_APPOINTMENT", "APPOINTMENT",
                appointment.getPatient().getId());

        return AppointmentResponse.from(saved);
    }

    @Transactional
    public AppointmentResponse cancel(Authentication authentication, UUID appointmentId) {
        User user = findUser(authentication);
        Appointment appointment = findAppointment(appointmentId);

        boolean isDoctor = appointment.getDoctor().getId().equals(user.getId());
        boolean isPatient = appointment.getPatient().getUser().getId().equals(user.getId());

        if (!isDoctor && !isPatient) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to cancel this appointment");
        }

        requireStatus(appointment, ACTIVE,
                "Only requested or confirmed appointments can be cancelled");

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment saved = appointmentRepository.save(appointment);

        auditService.log(authentication, "CANCEL_APPOINTMENT", "APPOINTMENT",
                appointment.getPatient().getId());

        return AppointmentResponse.from(saved);
    }

    @Transactional
    public AppointmentResponse complete(Authentication authentication, UUID appointmentId) {
        User user = findUser(authentication);
        Appointment appointment = findAppointment(appointmentId);

        requireDoctorOf(appointment, user);
        requireStatus(appointment, List.of(AppointmentStatus.CONFIRMED),
                "Only confirmed appointments can be completed");

        appointment.setStatus(AppointmentStatus.COMPLETED);
        Appointment saved = appointmentRepository.save(appointment);

        auditService.log(authentication, "COMPLETE_APPOINTMENT", "APPOINTMENT",
                appointment.getPatient().getId());

        return AppointmentResponse.from(saved);
    }

    @Transactional
    public List<AppointmentResponse> listForPatient(Authentication authentication, UUID patientId) {
        User user = findUser(authentication);
        PatientProfile patient = findPatient(patientId);

        if (!patient.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only view your own appointments");
        }

        auditService.log(authentication, "VIEW_APPOINTMENTS", "APPOINTMENT", patientId);

        return appointmentRepository.findByPatientIdOrderByScheduledAtDesc(patientId)
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Transactional
    public List<AppointmentResponse> listForDoctor(Authentication authentication) {
        User user = findUser(authentication);

        if (user.getRole() != Role.DOCTOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only doctors have an appointment schedule");
        }

        auditService.log(authentication, "VIEW_DOCTOR_SCHEDULE", "APPOINTMENT", null);

        return appointmentRepository.findByDoctorIdOrderByScheduledAtAsc(user.getId())
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    private void requireDoctorOf(Appointment appointment, User user) {
        if (!appointment.getDoctor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the doctor of this appointment can do this");
        }
    }

    private void requireStatus(Appointment appointment, List<AppointmentStatus> allowed, String message) {
        if (!allowed.contains(appointment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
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

    private Appointment findAppointment(UUID appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }
}