package com.medivanta.backend.analytics;

import com.medivanta.backend.appointment.AppointmentStatus;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.followup.FollowUpStatus;
import com.medivanta.backend.user.Role;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminAnalyticsService {

    private final EntityManager em;
    private final AuditService auditService;
    private final int minCellSize;

    public AdminAnalyticsService(EntityManager em,
                                 AuditService auditService,
                                 @Value("${app.analytics.min-cell-size}") int minCellSize) {
        this.em = em;
        this.auditService = auditService;
        this.minCellSize = minCellSize;
    }

    @Transactional
    public AdminOverviewResponse overview(Authentication authentication) {
        Map<String, String> totals = new LinkedHashMap<>();
        totals.put("patientProfiles", protect(count("PatientProfile")));
        totals.put("medicalRecords", protect(count("MedicalRecord")));
        totals.put("labReports", protect(count("LabReport")));
        totals.put("prescriptions", protect(count("Prescription")));
        totals.put("appointments", protect(count("Appointment")));
        totals.put("followUps", protect(count("FollowUp")));

        Map<String, Long> roles = grouped(
                "select u.role, count(u) from User u group by u.role", null, null);
        Map<String, Long> appointments = grouped(
                "select a.status, count(a) from Appointment a group by a.status", null, null);
        Map<String, Long> followUps = grouped(
                "select f.status, count(f) from FollowUp f group by f.status", null, null);

        Instant since = Instant.now().minus(7, ChronoUnit.DAYS);
        Map<String, Long> actions = grouped(
                "select a.action, count(a) from AuditLog a where a.createdAt >= :since group by a.action",
                "since", since);

        Map<String, String> actionsProtected = new LinkedHashMap<>();
        actions.forEach((name, n) -> actionsProtected.put(name, protect(n)));

        auditService.log(authentication, "VIEW_ADMIN_OVERVIEW", "ANALYTICS", null);

        return new AdminOverviewResponse(
                totals,
                filled(Role.class, roles),
                filled(AppointmentStatus.class, appointments),
                filled(FollowUpStatus.class, followUps),
                actionsProtected,
                minCellSize,
                "Counts of records, not people. Counts from 1 to " + (minCellSize - 1)
                        + " are hidden as '<" + minCellSize + "' to avoid identifying individuals."
        );
    }

    private long count(String entity) {
        return em.createQuery("select count(e) from " + entity + " e", Long.class).getSingleResult();
    }

    private Map<String, Long> grouped(String jpql, String paramName, Object paramValue) {
        var query = em.createQuery(jpql, Object[].class);
        if (paramName != null) {
            query.setParameter(paramName, paramValue);
        }
        Map<String, Long> result = new LinkedHashMap<>();
        for (Object[] row : query.getResultList()) {
            result.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return result;
    }

    private <E extends Enum<E>> Map<String, String> filled(Class<E> type, Map<String, Long> counts) {
        Map<String, String> out = new LinkedHashMap<>();
        for (E value : type.getEnumConstants()) {
            out.put(value.name(), protect(counts.getOrDefault(value.name(), 0L)));
        }
        return out;
    }

    private String protect(long n) {
        if (n == 0) {
            return "0";
        }
        if (n < minCellSize) {
            return "<" + minCellSize;
        }
        return String.valueOf(n);
    }
}