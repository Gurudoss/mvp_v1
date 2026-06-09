package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.response.StudentProfileResponse;
import com.trustanddonate.backend.mvp_v1.dto.StudentProfileDto;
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

    public StudentProfile createOrUpdateProfile(String email, StudentProfileDto dto) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        StudentProfile profile = repo.findByUser(user)
                .orElse(new StudentProfile());

        profile.setUser(user);

        // ✅ Full Name
        if (dto.getFullName() != null) {
            if (dto.getFullName().length() < 3) {
                throw new IllegalArgumentException("Full name must be at least 3 characters long.");
            }
            profile.setFullName(dto.getFullName());
        }

        // ✅ Phone Number
        if (dto.getPhoneNumber() != null) {
            if (dto.getPhoneNumber().length() < 10) {
                throw new IllegalArgumentException("Phone number must be at least 10 digits long.");
            }
            profile.setPhoneNumber(dto.getPhoneNumber());
        }

        // ✅ Other fields
        if (dto.getCollegeName() != null) profile.setCollegeName(dto.getCollegeName());
        if (dto.getCourse() != null) profile.setCourse(dto.getCourse());
        if (dto.getCity() != null) profile.setCity(dto.getCity());
        if (dto.getState() != null) profile.setState(dto.getState());

        return repo.save(profile);
    }

    public StudentProfileResponse getMyProfile(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        StudentProfileResponse response = new StudentProfileResponse();

        var optionalProfile = repo.findByUser(user);

        if (optionalProfile.isEmpty()) {
            response.setProfileCompleted(false);
            return response;
        }

        StudentProfile profile = optionalProfile.get();

        response.setProfileCompleted(
                profile.getFullName() != null && !profile.getFullName().isBlank()
        );

        response.setFullName(profile.getFullName());
        response.setPhoneNumber(profile.getPhoneNumber());
        response.setCollegeName(profile.getCollegeName());
        response.setCourse(profile.getCourse());
        response.setCity(profile.getCity());
        response.setState(profile.getState());

        return response;
    }
}