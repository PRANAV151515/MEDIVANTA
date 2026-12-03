package com.medivanta.backend.patient;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientProfileRequest(

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @Pattern(regexp = "MALE|FEMALE|OTHER", message = "Gender must be MALE, FEMALE or OTHER")
        String gender,

        @Pattern(regexp = "(A|B|AB|O)[+-]", message = "Blood group must be like A+, O-, AB+")
        String bloodGroup,

        @Size(max = 15, message = "Phone number is too long")
        String phone,

        @Size(max = 1000, message = "Allergies text is too long")
        String allergies
) {
}