package com.medivanta.backend.report;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients/{patientId}/reports")
@RequiredArgsConstructor
public class LabReportController {

    private final LabReportService reportService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LabReportResponse upload(Authentication authentication,
                                    @PathVariable UUID patientId,
                                    @RequestParam("file") MultipartFile file) {
        return reportService.upload(authentication, patientId, file);
    }

    @GetMapping
    public List<LabReportResponse> list(Authentication authentication,
                                        @PathVariable UUID patientId) {
        return reportService.listForPatient(authentication, patientId);
    }
}