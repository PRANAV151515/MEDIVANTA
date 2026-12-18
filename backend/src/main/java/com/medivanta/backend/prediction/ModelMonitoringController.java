package com.medivanta.backend.prediction;

import com.medivanta.backend.audit.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/models")
@RequiredArgsConstructor
public class ModelMonitoringController {

    private final MlClient mlClient;
    private final AuditService auditService;

    @GetMapping("/heart/metrics")
    public ModelMetricsResponse heartMetrics(Authentication authentication) {
        ModelMetricsResponse metrics = mlClient.getHeartMetrics();
        auditService.log(authentication, "VIEW_MODEL_METRICS", "MODEL", null);
        return metrics;
    }

    @GetMapping("/diabetes/metrics")
    public ModelMetricsResponse diabetesMetrics(Authentication authentication) {
        ModelMetricsResponse metrics = mlClient.getDiabetesMetrics();
        auditService.log(authentication, "VIEW_MODEL_METRICS", "MODEL", null);
        return metrics;
    }

    @GetMapping("/parkinsons/metrics")
    public Map<String, Object> parkinsonsMetrics(Authentication authentication) {
        Map<String, Object> metrics = mlClient.getParkinsonsMetrics();
        auditService.log(authentication, "VIEW_MODEL_METRICS", "MODEL", null);
        return metrics;
    }
}