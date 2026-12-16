package com.medivanta.backend.prediction;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DiabetesRiskRequest(

        @NotNull @Min(18) @Max(100) Integer age,
        @NotNull @Min(0) @Max(1) Integer gender,
        @NotNull @Min(0) @Max(1) Integer polyuria,
        @NotNull @Min(0) @Max(1) Integer polydipsia,
        @NotNull @Min(0) @Max(1) @JsonProperty("sudden_weight_loss") @JsonAlias("suddenWeightLoss") Integer suddenWeightLoss,
        @NotNull @Min(0) @Max(1) Integer weakness,
        @NotNull @Min(0) @Max(1) Integer polyphagia,
        @NotNull @Min(0) @Max(1) @JsonProperty("genital_thrush") @JsonAlias("genitalThrush") Integer genitalThrush,
        @NotNull @Min(0) @Max(1) @JsonProperty("visual_blurring") @JsonAlias("visualBlurring") Integer visualBlurring,
        @NotNull @Min(0) @Max(1) Integer itching,
        @NotNull @Min(0) @Max(1) Integer irritability,
        @NotNull @Min(0) @Max(1) @JsonProperty("delayed_healing") @JsonAlias("delayedHealing") Integer delayedHealing,
        @NotNull @Min(0) @Max(1) @JsonProperty("partial_paresis") @JsonAlias("partialParesis") Integer partialParesis,
        @NotNull @Min(0) @Max(1) @JsonProperty("muscle_stiffness") @JsonAlias("muscleStiffness") Integer muscleStiffness,
        @NotNull @Min(0) @Max(1) Integer alopecia,
        @NotNull @Min(0) @Max(1) Integer obesity
) {
}