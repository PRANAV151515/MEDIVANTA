package com.medivanta.backend.record;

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
@RequestMapping("/api/patients/{patientId}/records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService recordService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecordResponse addRecord(Authentication authentication,
                                           @PathVariable UUID patientId,
                                           @Valid @RequestBody MedicalRecordRequest request) {
        return recordService.addRecord(authentication, patientId, request);
    }

    @GetMapping
    public List<MedicalRecordResponse> listRecords(Authentication authentication,
                                                   @PathVariable UUID patientId) {
        return recordService.listForPatient(authentication, patientId);
    }
}