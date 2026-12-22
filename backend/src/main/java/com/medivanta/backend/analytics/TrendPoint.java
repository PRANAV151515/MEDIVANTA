package com.medivanta.backend.analytics;

import java.time.Instant;

public record TrendPoint(
        Instant recordedAt,
        double value,
        String status
) {
}