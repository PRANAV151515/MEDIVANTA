package com.medivanta.backend.prediction;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/patients/{patientId}/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping("/heart")
    public HeartRiskResponse heart(Authentication authentication,
                                   @PathVariable UUID patientId,
                                   @Valid @RequestBody HeartRiskRequest request) {
        return predictionService.estimateHeart(authentication, patientId, request);
    }

    @PostMapping("/diabetes")
    public HeartRiskResponse diabetes(Authentication authentication,
                                      @PathVariable UUID patientId,
                                      @Valid @RequestBody DiabetesRiskRequest request) {
        return predictionService.estimateDiabetes(authentication, patientId, request);
    }

    @PostMapping("/parkinsons")
    public HeartRiskResponse parkinsons(Authentication authentication,
                                        @PathVariable UUID patientId,
                                        @Valid @RequestBody ParkinsonsRiskRequest request) {
        return predictionService.estimateParkinsons(authentication, patientId, request);
    }
}