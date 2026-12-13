package com.medivanta.backend.report;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportSummarizer {

    private final FindingExplainer explainer;

    public List<ExplainedFinding> explain(List<LabFinding> findings) {
        return findings.stream()
                .map(f -> new ExplainedFinding(
                        f.testName(), f.value(), f.unit(), f.low(), f.high(),
                        f.status(), explainer.explain(f)))
                .toList();
    }

    public String summarize(List<LabFinding> findings) {
        if (findings.isEmpty()) {
            return "No recognised lab values were found in this report. "
                    + "If the PDF is a scanned image, its text could not be read.";
        }

        List<LabFinding> abnormal = findings.stream()
                .filter(f -> !"NORMAL".equals(f.status()))
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append(findings.size()).append(" test values were recognised in this report. ");

        if (abnormal.isEmpty()) {
            sb.append("All of them are within the general reference ranges.");
        } else {
            sb.append(findings.size() - abnormal.size()).append(" are within range and ")
                    .append(abnormal.size()).append(" are outside the general reference range: ")
                    .append(abnormal.stream()
                            .map(f -> f.testName() + " (" + f.status().toLowerCase() + ")")
                            .collect(Collectors.joining(", ")))
                    .append(".");
        }

        if (has(findings, "Fasting Glucose", "HIGH") && has(findings, "HbA1c", "HIGH")) {
            sb.append(" Both fasting glucose and HbA1c are above range. "
                    + "Doctors look at these two together when screening for prediabetes or diabetes.");
        }

        int lipidFlags = 0;
        if (has(findings, "Total Cholesterol", "HIGH")) lipidFlags++;
        if (has(findings, "LDL Cholesterol", "HIGH")) lipidFlags++;
        if (has(findings, "Triglycerides", "HIGH")) lipidFlags++;
        if (has(findings, "HDL Cholesterol", "LOW")) lipidFlags++;

        if (lipidFlags >= 2) {
            sb.append(" Several cholesterol-related values are outside range. "
                    + "Doctors consider these together when estimating long-term heart risk.");
        }

        sb.append(" Please discuss these results with a doctor.");

        return sb.toString();
    }

    private boolean has(List<LabFinding> findings, String testName, String status) {
        return findings.stream()
                .anyMatch(f -> f.testName().equals(testName) && f.status().equals(status));
    }
}