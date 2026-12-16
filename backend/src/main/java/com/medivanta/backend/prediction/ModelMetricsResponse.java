package com.medivanta.backend.prediction;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;
import java.util.Map;

public record ModelMetricsResponse(
        List<String> features,
        @JsonAlias("train_rows") Integer trainRows,
        @JsonAlias("test_rows") Integer testRows,
        Map<String, ModelResult> results
) {

    public record ModelResult(
            @JsonAlias("cv_auc_mean") Double cvAucMean,
            @JsonAlias("cv_auc_std") Double cvAucStd,
            @JsonAlias("test_accuracy") Double testAccuracy,
            @JsonAlias("test_auc") Double testAuc,
            @JsonAlias("test_precision") Double testPrecision,
            @JsonAlias("test_recall") Double testRecall,
            @JsonAlias("test_f1") Double testF1,
            @JsonAlias("true_negative") Integer trueNegative,
            @JsonAlias("false_positive") Integer falsePositive,
            @JsonAlias("false_negative") Integer falseNegative,
            @JsonAlias("true_positive") Integer truePositive
    ) {
    }
}