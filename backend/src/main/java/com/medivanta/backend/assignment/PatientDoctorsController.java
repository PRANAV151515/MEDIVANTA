package com.medivanta.backend.assignment;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients/{patientId}/doctors")
@RequiredArgsConstructor
public class PatientDoctorsController {

    private final PatientDoctorsService patientDoctorsService;

    @GetMapping
    public List<DoctorSummary> myDoctors(Authentication authentication,
                                         @PathVariable UUID patientId) {
        return patientDoctorsService.myDoctors(authentication, patientId);
    }
}