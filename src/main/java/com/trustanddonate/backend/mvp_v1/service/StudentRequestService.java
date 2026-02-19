package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;
import com.trustanddonate.backend.mvp_v1.model.UrgencyLevel;
import com.trustanddonate.backend.mvp_v1.model.StudentProfile;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudentRequestService {
    private final FileStorageService fileStorageService;
    private final StudentRequestRepository repo;
private final RequestTrackingService trackingService;
private final StudentProfileRepository profileRepo;

public StudentRequestService(
        StudentRequestRepository repo,
        FileStorageService fileStorageService,
        RequestTrackingService trackingService,
        StudentProfileRepository profileRepo) {

    this.fileStorageService = fileStorageService;
    this.repo = repo;
    this.trackingService = trackingService;
    this.profileRepo = profileRepo;

    }

    // =========================
    // CREATE REQUEST
    // =========================
    public StudentRequest create(User student, CreateRequestDto dto) {

    // 🔒 Check profile completed
    StudentProfile profile = profileRepo.findByUserId(student.getId())
            .orElseThrow(() ->
                    new RuntimeException("Please complete your profile before creating a request"));

    // 1️⃣ Validate deadline
    if (dto.getDeadline() == null) {
        throw new IllegalArgumentException("Deadline is required");
    }

    if (dto.getDeadline().isBefore(LocalDate.now())) {
        throw new IllegalArgumentException("Deadline cannot be in the past");
    }

    // 2️⃣ Create entity
    StudentRequest r = new StudentRequest();
    r.setStudent(student);
    r.setAmountRequested(dto.getAmountRequested());
    r.setPurpose(dto.getPurpose());
    r.setDeadline(dto.getDeadline());
    r.setStatus(RequestStatus.CREATED);

    // 3️⃣ Urgency calculation
    UrgencyLevel urgency = UrgencyCalculator.calculate(dto.getDeadline());
    r.setUrgency(urgency);

    // 4️⃣ Save
    StudentRequest savedRequest = repo.save(r);

    // 5️⃣ Tracking
    trackingService.track(
            savedRequest,
            RequestStatus.CREATED,
            "STUDENT",
            "Request created by student"
    );

    return savedRequest;
}


    // =========================
    // GET MY REQUESTS
    // =========================
    public List<StudentRequest> getMyRequests(User student) {
        return repo.findByStudentWithDocuments(student);
    }

    // =========================
    // GET SINGLE REQUEST (OWNERSHIP SAFE)
    // =========================
    public StudentRequest getMyRequestById(Long id, User student) {
        return repo.findByIdAndStudentWithDocuments(id, student)
                .orElseThrow(() ->
                        new RuntimeException("Request not found or access denied"));
    }

    // =========================
    // STEP 5: STUDENT COMPLETION PROOF
    // =========================
    @Transactional
    public StudentRequest submitCompletionProof(
            Long requestId,
            User student,
            String thankYouMessage,
            MultipartFile feeReceipt,
            MultipartFile admissionProof
    ) throws Exception {
        StudentRequest req = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() -> new RuntimeException("Request not found or access denied"));

        // Assuming a guard method exists: RequestStateGuard.ensureCanComplete(req.getStatus());
        if (req.getStatus() != RequestStatus.DISBURSED) {
            throw new IllegalStateException("Cannot submit proof until funds are disbursed.");
        }

        if (feeReceipt != null && !feeReceipt.isEmpty()) {
            String path = fileStorageService.saveFile(feeReceipt);
            req.setCompletionFeeReceiptPath(path);
        }

        if (admissionProof != null && !admissionProof.isEmpty()) {
            String path = fileStorageService.saveFile(admissionProof);
            req.setCompletionProofPath(path);
        }

        req.setCompletionThankYouMessage(thankYouMessage);
        req.setStatus(RequestStatus.COMPLETED);

        StudentRequest saved = repo.save(req);

        trackingService.track(
                saved,
                RequestStatus.COMPLETED,
                "STUDENT",
                "Student uploaded completion proof and a thank you note."
        );

        return saved;
    }
}
