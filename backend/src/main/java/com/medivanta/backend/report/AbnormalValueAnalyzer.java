package com.medivanta.backend.report;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AbnormalValueAnalyzer {

    private record TestDefinition(String name, String namePattern, String unit, Double low, Double high) {
    }

    private static final List<TestDefinition> TESTS = List.of(
            new TestDefinition("Hemoglobin",
                    "(?<!glycated )(?<!glycosylated )(?:hemoglobin|haemoglobin)(?!\\s*a1c)",
                    "g/dL", 12.0, 17.5),
            new TestDefinition("Fasting Glucose",
                    "fasting\\s+(?:blood\\s+)?(?:glucose|sugar)|fbs",
                    "mg/dL", 70.0, 99.0),
            new TestDefinition("HbA1c",
                    "hba1c|hemoglobin\\s*a1c|glycated\\s+hemoglobin",
                    "%", 4.0, 5.6),
            new TestDefinition("Total Cholesterol",
                    "total\\s+cholesterol",
                    "mg/dL", null, 200.0),
            new TestDefinition("LDL Cholesterol",
                    "ldl(?:\\s+cholesterol)?",
                    "mg/dL", null, 100.0),
            new TestDefinition("HDL Cholesterol",
                    "hdl(?:\\s+cholesterol)?",
                    "mg/dL", 40.0, null),
            new TestDefinition("Triglycerides",
                    "triglycerides?",
                    "mg/dL", null, 150.0),
            new TestDefinition("Creatinine",
                    "(?:serum\\s+)?creatinine",
                    "mg/dL", 0.6, 1.3),
            new TestDefinition("TSH",
                    "tsh",
                    "mIU/L", 0.4, 4.0)
    );

    public List<LabFinding> analyze(String text) {
        List<LabFinding> findings = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return findings;
        }

        for (TestDefinition test : TESTS) {
            Pattern pattern = Pattern.compile(
                    "(?i)(?:" + test.namePattern() + ")[^0-9\\n]{0,30}(\\d+(?:\\.\\d+)?)");
            Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                double value = Double.parseDouble(matcher.group(1));
                findings.add(new LabFinding(
                        test.name(), value, test.unit(),
                        test.low(), test.high(),
                        statusOf(value, test.low(), test.high())));
            }
        }

        return findings;
    }

    private String statusOf(double value, Double low, Double high) {
        if (low != null && value < low) {
            return "LOW";
        }
        if (high != null && value > high) {
            return "HIGH";
        }
        return "NORMAL";
    }
}