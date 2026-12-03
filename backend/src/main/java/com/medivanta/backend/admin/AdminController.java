package com.medivanta.backend.admin;

import com.medivanta.backend.auth.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/ping")
    public String ping() {
        return "Welcome, admin!";
    }

    @PostMapping("/doctors")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createDoctor(Authentication authentication,
                                     @Valid @RequestBody CreateDoctorRequest request) {
        return adminService.createDoctor(authentication, request);
    }

    @PostMapping("/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, UUID> assignPatient(Authentication authentication,
                                           @Valid @RequestBody AssignmentRequest request) {
        return adminService.assignPatient(authentication, request);
    }
}