package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.StudentProfileResponse;
import com.trustanddonate.backend.mvp_v1.model.StudentProfile;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentProfileService {

    private final StudentProfileRepository repo;
    private final UserRepository userRepo;

    public StudentProfileService(StudentProfileRepository repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    // ✅ FIX: added collegeName and course params to match controller call
    public StudentProfile createOrUpdateProfile(
            String email,
            String fullName,
            String phoneNumber,
            String collegeName,   // ✅ NEW
            String course,        // ✅ NEW
            String city,
            String state
    ) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = repo.findByUserId(user.getId())
                .orElse(new StudentProfile());

        if (profile.getId() == null) {
            profile.setUser(user);
        }

        profile.setFullName(fullName);
        profile.setPhoneNumber(phoneNumber);
        profile.setCollegeName(collegeName); // ✅ NEW
        profile.setCourse(course);           // ✅ NEW
        profile.setCity(city);
        profile.setState(state);

        return repo.save(profile);
    }

    public StudentProfileResponse getMyProfile(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfileResponse response = new StudentProfileResponse();

        var optionalProfile = repo.findByUserId(user.getId());

        if (optionalProfile.isEmpty()) {
            response.setProfileCompleted(false);
            return response;
        }

        StudentProfile profile = optionalProfile.get();

        // ✅ Frontend checks profile.fullName to decide if profile is complete
        response.setProfileCompleted(profile.getFullName() != null && !profile.getFullName().isBlank());
        response.setFullName(profile.getFullName());
        response.setPhoneNumber(profile.getPhoneNumber());
        response.setCollegeName(profile.getCollegeName()); // ✅ NEW
        response.setCourse(profile.getCourse());           // ✅ NEW
        response.setCity(profile.getCity());
        response.setState(profile.getState());

        return response;
    }
}