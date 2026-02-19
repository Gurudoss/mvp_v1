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

    public StudentProfile createProfile(String email,
                                        String fullName,
                                        String college,
                                        String course,
                                        String year,
                                        String phone,
                                        String collegeUpiId,
                                        String collegeBankAccountDetails) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 🔥 Prevent duplicate profile
        if(repo.findByUserId(user.getId()).isPresent()){
            throw new RuntimeException("Profile already exists");
        }

        StudentProfile profile = new StudentProfile();
        profile.setUser(user);
        profile.setFullName(fullName);
        profile.setCollegeName(college);
        profile.setCourse(course);
        profile.setYearOfStudy(year);
        profile.setPhoneNumber(phone);
        profile.setCollegeUpiId(collegeUpiId);
        profile.setCollegeBankAccountDetails(collegeBankAccountDetails);

        return repo.save(profile);
    }

   

public StudentProfileResponse getMyProfile(String email){

    // 🔥 load REAL user from database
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
    response.setCollegeName(profile.getCollegeName());
    response.setCourse(profile.getCourse());
    response.setYearOfStudy(profile.getYearOfStudy());
    response.setPhoneNumber(profile.getPhoneNumber());
    response.setCollegeUpiId(profile.getCollegeUpiId());
    response.setCollegeBankAccountDetails(profile.getCollegeBankAccountDetails());

    return response;
}


    
}
