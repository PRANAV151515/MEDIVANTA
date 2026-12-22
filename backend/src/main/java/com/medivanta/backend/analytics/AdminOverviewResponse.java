package com.medivanta.backend.analytics;

import java.util.Map;

public record AdminOverviewResponse(
        Map<String, String> totals,
        Map<String, String> usersByRole,
        Map<String, String> appointmentsByStatus,
        Map<String, String> followUpsByStatus,
        Map<String, String> auditActionsLast7Days,
        int minCellSize,
        String note
) {
}