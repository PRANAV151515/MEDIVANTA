package com.medivanta.backend.report;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FindingExplainer {

    private record Info(String meaning, String lowNote, String highNote) {
    }

    private static final Map<String, Info> INFO = Map.of(
            "Hemoglobin", new Info(
                    "Hemoglobin is a protein in red blood cells that carries oxygen around the body.",
                    "Low levels are commonly linked with anemia, which can have many causes such as low iron or vitamin deficiency.",
                    "High levels can be seen with dehydration, living at high altitude, smoking, or some blood conditions."),
            "Fasting Glucose", new Info(
                    "Fasting glucose is the blood sugar level after not eating for at least 8 hours.",
                    "Low blood sugar can cause shakiness, sweating or weakness and has several possible causes.",
                    "A higher fasting sugar can be an early sign of prediabetes or diabetes, and needs a doctor's confirmation."),
            "HbA1c", new Info(
                    "HbA1c shows the average blood sugar level over roughly the last 2 to 3 months.",
                    "Unusually low values are uncommon and can sometimes relate to blood conditions.",
                    "Values above the usual range suggest sugar has been running high. Doctors use this test to screen for prediabetes and diabetes."),
            "Total Cholesterol", new Info(
                    "Total cholesterol is the overall amount of cholesterol, a fatty substance, in the blood.",
                    null,
                    "High levels are linked with higher long-term heart and blood vessel risk, especially along with other risk factors."),
            "LDL Cholesterol", new Info(
                    "LDL is often called bad cholesterol because it can build up in blood vessel walls.",
                    null,
                    "A high LDL is associated with increased heart disease risk."),
            "HDL Cholesterol", new Info(
                    "HDL is often called good cholesterol because it helps clear cholesterol from the blood.",
                    "A low HDL is associated with higher heart disease risk. Regular exercise and a healthy diet often help.",
                    null),
            "Triglycerides", new Info(
                    "Triglycerides are a type of fat in the blood that comes from food and is also made by the body.",
                    null,
                    "High levels are linked with excess sugar, refined carbohydrates, alcohol, overweight or diabetes, and add to heart risk when very high."),
            "Creatinine", new Info(
                    "Creatinine is a waste product from muscles that the kidneys filter out of the blood.",
                    "Low levels can be seen with low muscle mass or during pregnancy.",
                    "High levels can suggest the kidneys are filtering less well, and can also be seen with dehydration or heavy muscle mass."),
            "TSH", new Info(
                    "TSH is a hormone from the brain that tells the thyroid gland how much thyroid hormone to make.",
                    "A low TSH is commonly seen with an overactive thyroid.",
                    "A high TSH is commonly seen with an underactive thyroid.")
    );

    public String explain(LabFinding finding) {
        Info info = INFO.get(finding.testName());

        if (info == null) {
            return "";
        }

        String note = switch (finding.status()) {
            case "LOW" -> info.lowNote();
            case "HIGH" -> info.highNote();
            default -> null;
        };

        return note == null ? info.meaning() : info.meaning() + " " + note;
    }
}