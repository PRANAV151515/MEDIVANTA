package com.medivanta.backend.report;

import com.medivanta.backend.assignment.DoctorPatientAssignmentRepository;
import com.medivanta.backend.audit.AuditService;
import com.medivanta.backend.patient.PatientProfile;
import com.medivanta.backend.patient.PatientProfileRepository;
import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LabReportService {

    private final LabReportRepository reportRepository;
    private final PatientProfileRepository patientRepository;
    private final UserRepository userRepository;
    private final DoctorPatientAssignmentRepository assignmentRepository;
    private final FileStorageService fileStorageService;
    private final PdfTextExtractor pdfTextExtractor;
    private final AbnormalValueAnalyzer analyzer;
    private final ReportSummarizer summarizer;
    private final AuditService auditService;

    @Transactional
    public LabReportResponse upload(Authentication authentication, UUID patientId, MultipartFile file) {
        User user = findUser(authentication.getName());
        PatientProfile patient = findPatient(patientId);
        checkAccess(user, patient);

        String storedName = fileStorageService.storePdf(file);
        Path storedPath = fileStorageService.resolve(storedName);
        String text = pdfTextExtractor.extract(storedPath);

        LabReport report = new LabReport();
        report.setPatient(patient);
        report.setUploadedBy(user);
        report.setOriginalFileName(cleanFileName(file.getOriginalFilename()));
        report.setStoredFileName(storedName);
        report.setContentType("application/pdf");
        report.setSizeBytes(file.getSize());
        report.setExtractedText(text);
        report.setStatus(text.isBlank() ? "NO_TEXT" : "ANALYZED");

        LabReport saved = reportRepository.save(report);

        auditService.log(authentication, "UPLOAD_LAB_REPORT", "LAB_REPORT", patientId);

        List<LabFinding> findings = analyzer.analyze(text);
        return LabReportResponse.from(saved, summarizer.explain(findings), summarizer.summarize(findings));
    }

    @Transactional
    public List<LabReportResponse> listForPatient(Authentication authentication, UUID patientId) {
        User user = findUser(authentication.getName());
        PatientProfile patient = findPatient(patientId);
        checkAccess(user, patient);

        auditService.log(authentication, "VIEW_LAB_REPORTS", "LAB_REPORT", patientId);

        return reportRepository.findByPatientIdOrderByUploadedAtDesc(patientId)
                .stream()
                .map(report -> {
                    List<LabFinding> findings = analyzer.analyze(report.getExtractedText());
                    return LabReportResponse.from(report, summarizer.explain(findings), summarizer.summarize(findings));
                })
                .toList();
    }

    private void checkAccess(User user, PatientProfile patient) {
        boolean isOwner = patient.getUser().getId().equals(user.getId());
        boolean isAssignedDoctor = user.getRole() == Role.DOCTOR
                && assignmentRepository.existsByDoctorIdAndPatientId(user.getId(), patient.getId());

        if (!isOwner && !isAssignedDoctor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to access these reports");
        }
    }

    private String cleanFileName(String name) {
        if (name == null || name.isBlank()) {
            return "report.pdf";
        }
        String cleaned = name.replaceAll("[\\\\/]", "_").trim();
        return cleaned.length() > 200 ? cleaned.substring(0, 200) : cleaned;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private PatientProfile findPatient(UUID patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }
}