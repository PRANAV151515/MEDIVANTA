package com.medivanta.backend.appointment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/patients/{patientId}/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(Authentication authentication,
                                    @PathVariable UUID patientId,
                                    @Valid @RequestBody AppointmentRequest request) {
        return appointmentService.book(authentication, patientId, request);
    }

    @GetMapping("/patients/{patientId}/appointments")
    public List<AppointmentResponse> listForPatient(Authentication authentication,
                                                    @PathVariable UUID patientId) {
        return appointmentService.listForPatient(authentication, patientId);
    }

    @GetMapping("/doctor/appointments")
    public List<AppointmentResponse> listForDoctor(Authentication authentication) {
        return appointmentService.listForDoctor(authentication);
    }

    @PostMapping("/appointments/{appointmentId}/confirm")
    public AppointmentResponse confirm(Authentication authentication,
                                       @PathVariable UUID appointmentId) {
        return appointmentService.confirm(authentication, appointmentId);
    }

    @PostMapping("/appointments/{appointmentId}/cancel")
    public AppointmentResponse cancel(Authentication authentication,
                                      @PathVariable UUID appointmentId) {
        return appointmentService.cancel(authentication, appointmentId);
    }

    @PostMapping("/appointments/{appointmentId}/complete")
    public AppointmentResponse complete(Authentication authentication,
                                        @PathVariable UUID appointmentId) {
        return appointmentService.complete(authentication, appointmentId);
    }
}