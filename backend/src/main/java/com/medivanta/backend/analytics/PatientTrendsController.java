package com.medivanta.backend.analytics;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients/{patientId}/trends")
@RequiredArgsConstructor
public class PatientTrendsController {

    private final HealthTrendsService healthTrendsService;

    @GetMapping
    public List<TestTrend> trends(Authentication authentication,
                                  @PathVariable UUID patientId) {
        return healthTrendsService.trendsFor(authentication, patientId);
    }
}