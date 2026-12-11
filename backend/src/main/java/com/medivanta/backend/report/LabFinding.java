package com.medivanta.backend.report;

public record LabFinding(
        String testName,
        double value,
        String unit,
        Double low,
        Double high,
        String status
) {
}