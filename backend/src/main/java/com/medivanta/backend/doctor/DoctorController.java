package com.medivanta.backend.doctor;

import com.medivanta.backend.patient.PatientProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorDashboardService dashboardService;

    @GetMapping("/patients")
    public List<PatientProfileResponse> myPatients(Authentication authentication) {
        return dashboardService.myPatients(authentication);
    }
}