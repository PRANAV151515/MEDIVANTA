package com.medivanta.backend.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(Authentication authentication,
                    String action,
                    String resourceType,
                    UUID patientId) {

        AuditLog entry = new AuditLog();
        entry.setActorEmail(authentication.getName());
        entry.setActorRole(extractRole(authentication));
        entry.setAction(action);
        entry.setResourceType(resourceType);
        entry.setPatientId(patientId);

        auditLogRepository.save(entry);
    }

    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .orElse("UNKNOWN");
    }
}