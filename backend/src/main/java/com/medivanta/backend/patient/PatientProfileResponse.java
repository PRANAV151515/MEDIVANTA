package com.medivanta.backend.patient;

import java.time.LocalDate;
import java.util.UUID;

public record PatientProfileResponse(
        UUID id,
        String fullName,
        String email,
        LocalDate dateOfBirth,
        String gender,
        String bloodGroup,
        String phone,
        String allergies
) {

    public static PatientProfileResponse from(PatientProfile profile) {
        return new PatientProfileResponse(
                profile.getId(),
                profile.getUser().getFullName(),
                profile.getUser().getEmail(),
                profile.getDateOfBirth(),
                profile.getGender(),
                profile.getBloodGroup(),
                profile.getPhone(),
                profile.getAllergies()
        );
    }
}