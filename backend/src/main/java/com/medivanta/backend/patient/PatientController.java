package com.medivanta.backend.patient;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientProfileService patientProfileService;

    @GetMapping("/me")
    public PatientProfileResponse getMyProfile(Authentication authentication) {
        return patientProfileService.getMyProfile(authentication.getName());
    }

    @PutMapping("/me")
    public PatientProfileResponse updateMyProfile(Authentication authentication,
                                                  @Valid @RequestBody PatientProfileRequest request) {
        return patientProfileService.updateMyProfile(authentication.getName(), request);
    }
}