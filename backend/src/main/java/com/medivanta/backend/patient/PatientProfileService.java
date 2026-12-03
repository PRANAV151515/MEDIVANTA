package com.medivanta.backend.patient;

import com.medivanta.backend.user.Role;
import com.medivanta.backend.user.User;
import com.medivanta.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PatientProfileService {

    private final UserRepository userRepository;
    private final PatientProfileRepository profileRepository;

    @Transactional
    public PatientProfileResponse getMyProfile(String email) {
        return PatientProfileResponse.from(getOrCreate(email));
    }

    @Transactional
    public PatientProfileResponse updateMyProfile(String email, PatientProfileRequest request) {
        PatientProfile profile = getOrCreate(email);

        profile.setDateOfBirth(request.dateOfBirth());
        profile.setGender(request.gender());
        profile.setBloodGroup(request.bloodGroup());
        profile.setPhone(request.phone());
        profile.setAllergies(request.allergies());

        return PatientProfileResponse.from(profileRepository.save(profile));
    }

    private PatientProfile getOrCreate(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != Role.PATIENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only patients have a medical profile");
        }

        return profileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    PatientProfile profile = new PatientProfile();
                    profile.setUser(user);
                    return profileRepository.save(profile);
                });
    }
}