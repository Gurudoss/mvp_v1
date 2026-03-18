package com.trustanddonate.backend.mvp_v1.service;
import com.trustanddonate.backend.mvp_v1.model.StudentProfile;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentProfileResponse;

import org.springframework.stereotype.Service;



@Service
public class StudentProfileService {

    private final StudentProfileRepository repo;
    private final UserRepository userRepo;

    public StudentProfileService(StudentProfileRepository repo,
                                 UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    public StudentProfile createOrUpdateProfile(String email, // Identity
                                        String fullName, // Basic Info
                                        String phone,
                                        String city,
                                        String state) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Upsert logic: Find existing profile or create a new one.
        StudentProfile profile = repo.findByUserId(user.getId())
                .orElse(new StudentProfile());

        // If it's a new profile, associate it with the user.
        if (profile.getId() == null) {
            profile.setUser(user);
        }

        profile.setFullName(fullName);
        profile.setPhoneNumber(phone);
        profile.setCity(city);
        profile.setState(state);

        return repo.save(profile);
    }

   

public StudentProfileResponse getMyProfile(String email){

    // load REAL user from database
    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

    StudentProfileResponse response = new StudentProfileResponse();

    var optionalProfile = repo.findByUserId(user.getId());

    if(optionalProfile.isEmpty()){
        response.setProfileCompleted(false);
        return response;
    }

    StudentProfile profile = optionalProfile.get();

    response.setProfileCompleted(true);
    response.setFullName(profile.getFullName());
    response.setPhoneNumber(profile.getPhoneNumber());
    response.setCity(profile.getCity());
    response.setState(profile.getState());

    return response;
}


    
}
