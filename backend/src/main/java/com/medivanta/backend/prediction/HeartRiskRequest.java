package com.medivanta.backend.prediction;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record HeartRiskRequest(

        @NotNull @Min(18) @Max(100) Integer age,
        @NotNull @Min(0) @Max(1) Integer sex,
        @NotNull @Min(1) @Max(4) Integer cp,
        @NotNull @Min(60) @Max(250) Double trestbps,
        @NotNull @Min(80) @Max(700) Double chol,
        @NotNull @Min(0) @Max(1) Integer fbs,
        @NotNull @Min(0) @Max(2) Integer restecg,
        @NotNull @Min(50) @Max(230) Double thalach,
        @NotNull @Min(0) @Max(1) Integer exang,
        @NotNull @Min(0) @Max(10) Double oldpeak,
        @NotNull @Min(1) @Max(3) Integer slope,
        @Min(0) @Max(3) Integer ca,
        @Min(3) @Max(7) Integer thal
) {
}