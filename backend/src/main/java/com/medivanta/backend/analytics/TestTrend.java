package com.medivanta.backend.analytics;

import java.util.List;

public record TestTrend(
        String testName,
        String unit,
        Double low,
        Double high,
        List<TrendPoint> points,
        Double changeFromFirst
) {
}