package com.medivanta.backend.report;

public record ExplainedFinding(
        String testName,
        double value,
        String unit,
        Double low,
        Double high,
        String status,
        String explanation
) {
}