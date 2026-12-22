package com.medivanta.backend.analytics;

import com.medivanta.backend.assignment.DoctorPatientAssignmentRepository;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.patient.PatientProfileRepository;
import com.medivanta.backend.report.AbnormalValueAnalyzer;
import com.medivanta.backend.report.LabFinding;
import com.medivanta.backend.report.LabReport;
import com.medivanta.backend.report.LabReportRepository;
import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HealthTrendsService {

    private final LabReportRepository reportRepository;
    private final PatientProfileRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final AbnormalValueAnalyzer analyzer;
    private final AuditService auditService;

    @Transactional
    public List<TestTrend> trendsFor(Authentication authentication, UUID patientId) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        PatientProfile patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));

        boolean isOwner = patient.getUser().getId().equals(user.getId());
        boolean isAssignedDoctor = user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patientId);

        if (!isOwner && !isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You are not allowed to view these trends");
        }

        auditService.log(authentication, "VIEW_HEALTH_TRENDS", "LAB_REPORT", patientId);

        List<LabReport> reports = new ArrayList<>(
                reportRepository.findByPatientIdOrderByUploadedAtDesc(patientId));
        Collections.reverse(reports);

        Map<String, List<TrendPoint>> pointsByTest = new LinkedHashMap<>();
        Map<String, LabFinding> infoByTest = new LinkedHashMap<>();

        for (LabReport report : reports) {
            for (LabFinding finding : analyzer.analyze(report.getExtractedText())) {
                pointsByTest
                        .computeIfAbsent(finding.testName(), key -> new ArrayList<>())
                        .add(new TrendPoint(report.getUploadedAt(), finding.value(), finding.status()));
                infoByTest.putIfAbsent(finding.testName(), finding);
            }
        }

        List<TestTrend> trends = new ArrayList<>();

        for (Map.Entry<String, List<TrendPoint>> entry : pointsByTest.entrySet()) {
            LabFinding info = infoByTest.get(entry.getKey());
            List<TrendPoint> points = entry.getValue();

            Double change = null;
            if (points.size() >= 2) {
                double diff = points.get(points.size() - 1).value() - points.get(0).value();
                change = Math.round(diff * 100.0) / 100.0;
            }

            trends.add(new TestTrend(entry.getKey(), info.unit(), info.low(), info.high(), points, change));
        }

        return trends;
    }
}