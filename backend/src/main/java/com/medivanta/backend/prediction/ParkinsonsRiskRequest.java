package com.medivanta.backend.prediction;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record ParkinsonsRiskRequest(
        @NotEmpty Map<String, Double> measurements
) {
}