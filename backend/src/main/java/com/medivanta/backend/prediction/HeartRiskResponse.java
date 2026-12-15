package com.medivanta.backend.prediction;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public record HeartRiskResponse(
        Double estimate,
        Double baseline,
        @JsonAlias("top_factors") List<Factor> topFactors,
        @JsonAlias("model_info") ModelInfo modelInfo,
        String disclaimer
) {

    public record Factor(
            String feature,
            String label,
            Double value,
            String effect,
            @JsonAlias("shap_value") Double shapValue
    ) {
    }

    public record ModelInfo(
            String type,
            @JsonAlias("trained_on_rows") Integer trainedOnRows,
            @JsonAlias("cv_auc") Double cvAuc
    ) {
    }
}