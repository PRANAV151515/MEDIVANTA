package com.medivanta.backend.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDirectoryController {

    private final AdminDirectoryService directoryService;

    @GetMapping("/doctors")
    public List<AdminViews.DoctorInfo> doctors(Authentication authentication) {
        return directoryService.doctors(authentication);
    }

    @GetMapping("/patients")
    public List<AdminViews.PatientInfo> patients(Authentication authentication) {
        return directoryService.patients(authentication);
    }

    @GetMapping("/assignments")
    public List<AdminViews.AssignmentInfo> assignments(Authentication authentication) {
        return directoryService.assignments(authentication);
    }

    @GetMapping("/audit-logs")
    public List<AdminViews.AuditEntry> auditLogs(Authentication authentication,
                                                 @RequestParam(defaultValue = "50") int limit) {
        return directoryService.auditLogs(authentication, limit);
    }
}
