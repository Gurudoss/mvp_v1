package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;

import com.trustanddonate.backend.mvp_v1.repository.RequestTrackingRepository;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;

import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;


@Service
public class StudentRequestService {

    private final StudentRequestRepository repo;
    private final StudentProfileRepository profileRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;
    private final RequestDocumentRepository docRepo;
    private final RequestTrackingRepository trackingRepo;

    public StudentRequestService(
            StudentRequestRepository repo,
            StudentProfileRepository profileRepo,
            FileStorageService fileStorageService,
            RequestTrackingService trackingService,
            RequestDocumentRepository docRepo,
            RequestTrackingRepository trackingRepo
    ) {
        this.repo = repo;
        this.profileRepo = profileRepo;
        this.fileStorageService = fileStorageService;
        this.trackingService = trackingService;
        this.docRepo = docRepo;
        this.trackingRepo = trackingRepo;
    }

    // 📝 CREATE REQUEST
    public StudentRequest create(User student, StudentRequest reqData) {

        // Ensure student has a profile before creating a request.
        profileRepo.findByUserId(student.getId())
                .orElseThrow(() -> new IllegalStateException("Please complete your student profile before creating a request."));

        if (reqData.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Deadline cannot be in the past.");
        }

        reqData.setStudent(student);
        reqData.setStatus(RequestStatus.CREATED);
        reqData.setUrgency(UrgencyCalculator.calculate(reqData.getDeadline()));

        StudentRequest saved = repo.save(reqData);

        trackingService.track(
                saved,
                RequestStatus.CREATED,
                "STUDENT",
                "Request created by student"
        );

        return saved;
    }

    // 📄 VIEW MY REQUESTS (OWNERSHIP SAFE)
    @Transactional(readOnly = true)
    public Page<StudentRequest> getMyRequests(User student, Pageable pageable) {
        return repo.findByStudent(student, pageable);
    }

    // 📄 VIEW SINGLE REQUEST (OWNERSHIP SAFE)
    public StudentRequest getMyRequestById(
            Long id,
            User student
    ) {
        return repo.findByIdAndStudentWithDocuments(id, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));
    }

    // ✏️ EDIT REQUEST (DAY 33 IMMUTABILITY RULE)
    public StudentRequest update(
            Long requestId,
            User student,
            CreateRequestDto dto
    ) {
        StudentRequest req = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() ->
                        new NotFoundException("Request not found or access denied"));

        // 🔒 LOCK AFTER CREATED
        if (req.getStatus() != RequestStatus.CREATED) {
            throw new IllegalStateException("Only CREATED requests can be edited");
        }

        req.setAmountRequested(dto.getAmountRequested());
        req.setPurpose(dto.getPurpose());
        req.setDeadline(dto.getDeadline());

        return repo.save(req);
    }

    // STUDENT UPLOAD RECEIPT
    @Transactional
    public StudentRequest uploadReceipt(
            Long requestId,
            User student,
            String message,
            MultipartFile receipt
    ) throws Exception {

        StudentRequest req = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));

        if (req.getStatus() != RequestStatus.DISBURSED) {
            throw new IllegalStateException("Cannot upload receipt until funds have been disbursed.");
        }

        String path = fileStorageService.saveFile(receipt);

        req.setFeeReceiptPath(path);
        req.setReceiptUploadedBy("STUDENT");
        req.setCompletionThankYouMessage(message);
        req.setStatus(RequestStatus.COMPLETED);
        req.setCompletedAt(LocalDateTime.now());

        StudentRequest saved = repo.save(req);

        trackingService.track(
                saved,
                RequestStatus.COMPLETED,
                "STUDENT",
                "Student uploaded college fee receipt"
        );

        return saved;
    }

    @Transactional
    public void deleteRequest(Long requestId, User student) {
        // 1. Fetch Request with documents & Verify Ownership in one go.
        // This ensures documents are loaded so we have the file paths.
        StudentRequest request = repo.findByIdAndStudentWithDocuments(requestId, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));

        // 2. Guard: Ensure it hasn't been verified yet
        RequestStateGuard.ensureCanDelete(request.getStatus());

        // 3. Cleanup: Delete physical files associated with the request's documents.
        // This is safe because we eagerly fetched the documents in step 1.
        if (request.getDocuments() != null) {
            request.getDocuments().forEach(doc -> fileStorageService.deleteFile(doc.getFilePath()));
        }

        // 4. Delete the request. CascadeType.ALL and orphanRemoval=true will handle deleting
        // associated document and tracking records from the database automatically.
        repo.delete(request);
    }
}