package com.medivanta.backend.prescription;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients/{patientId}/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrescriptionResponse write(Authentication authentication,
                                      @PathVariable UUID patientId,
                                      @Valid @RequestBody PrescriptionRequest request) {
        return prescriptionService.write(authentication, patientId, request);
    }

    @GetMapping
    public List<PrescriptionResponse> list(Authentication authentication,
                                           @PathVariable UUID patientId) {
        return prescriptionService.list(authentication, patientId);
    }
}