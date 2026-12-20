package com.medivanta.backend.followup;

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
@RequestMapping("/api")
@RequiredArgsConstructor
public class FollowUpController {

    private final FollowUpService followUpService;

    @PostMapping("/patients/{patientId}/follow-ups")
    @ResponseStatus(HttpStatus.CREATED)
    public FollowUpResponse create(Authentication authentication,
                                   @PathVariable UUID patientId,
                                   @Valid @RequestBody FollowUpRequest request) {
        return followUpService.create(authentication, patientId, request);
    }

    @GetMapping("/patients/{patientId}/follow-ups")
    public List<FollowUpResponse> list(Authentication authentication,
                                       @PathVariable UUID patientId) {
        return followUpService.list(authentication, patientId);
    }

    @PostMapping("/follow-ups/{followUpId}/done")
    public FollowUpResponse markDone(Authentication authentication,
                                     @PathVariable UUID followUpId) {
        return followUpService.markDone(authentication, followUpId);
    }

    @PostMapping("/follow-ups/{followUpId}/cancel")
    public FollowUpResponse cancel(Authentication authentication,
                                   @PathVariable UUID followUpId) {
        return followUpService.cancel(authentication, followUpId);
    }
}