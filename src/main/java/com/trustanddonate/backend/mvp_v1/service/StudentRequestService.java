package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentProfileRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
<<<<<<< HEAD
import com.trustanddonate.backend.mvp_v1.repository.RequestTrackingRepository;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;

import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
=======
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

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

<<<<<<< HEAD
    // CREATE REQUEST
    public StudentRequest create(User student, CreateRequestDto dto) {

        StudentProfile profile = profileRepo.findByUserId(student.getId())
                .orElseThrow(() ->
                        new RuntimeException("Complete your profile first"));

        if (dto.getDeadline().isBefore(LocalDate.now())) {
            throw new RuntimeException("Deadline cannot be in the past");
        }

=======
    // 📝 CREATE REQUEST
    public StudentRequest create(User student, CreateRequestDto dto) {

>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        StudentRequest r = new StudentRequest();
        r.setStudent(student);
        r.setAmountRequested(dto.getAmountRequested());
        r.setPurpose(dto.getPurpose());
        r.setDeadline(dto.getDeadline());
        r.setStatus(RequestStatus.CREATED);
<<<<<<< HEAD
        r.setUrgency(UrgencyCalculator.calculate(dto.getDeadline()));

        StudentRequest saved = repo.save(r);

        trackingService.track(
                saved,
                RequestStatus.CREATED,
                "STUDENT",
                "Request created by student"
        );

        return saved;
    }

    public List<StudentRequest> getMyRequests(User student) {
        return repo.findByStudentWithDocuments(student);
    }

    public StudentRequest getMyRequestById(Long id, User student) {
        return repo.findByIdAndStudentWithDocuments(id, student)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));
=======

        return repo.save(r);
    }

    // 📄 VIEW MY REQUESTS (OWNERSHIP SAFE)
    public Page<StudentRequest> getMyRequests(
            User student,
            Pageable pageable
    ) {
        return repo.findByStudent(student, pageable);
    }

    // 📄 VIEW SINGLE REQUEST (OWNERSHIP SAFE)
    public StudentRequest getMyRequestById(
            Long id,
            User student
    ) {
        return repo.findByIdAndStudent(id, student)
                .orElseThrow(() ->
                        new NotFoundException("Request not found or access denied"));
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

        req.setAmountRequested(dto.amountRequested);
        req.setPurpose(dto.purpose);
        req.setDeadline(dto.deadline);

        return repo.save(req);
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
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
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (req.getStatus() != RequestStatus.DISBURSED) {
            throw new RuntimeException("Funds must be disbursed first");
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
        // 1. Fetch Request & Verify Ownership
        StudentRequest request = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() -> new RuntimeException("Request not found or access denied"));

        // 2. Guard: Ensure it hasn't been verified yet
        RequestStateGuard.ensureCanDelete(request.getStatus());

        // 3. Cleanup: Delete physical files associated with documents
        List<RequestDocument> documents = docRepo.findByRequestId(requestId);
        documents.forEach(doc -> fileStorageService.deleteFile(doc.getFilePath()));

        // 4. Delete document records from the database first to satisfy foreign key constraints.
        // IMPORTANT: Break association in memory to prevent Hibernate from cascading on deleted rows
        request.setDocuments(null);
        docRepo.deleteAll(documents);

        // 5. Delete tracking records to satisfy foreign key constraints
        List<RequestTracking> trackingEvents = trackingRepo.findByRequestOrderByCreatedAtAsc(request);

        // IMPORTANT: Break association in memory to prevent Hibernate from cascading on deleted rows
        request.setTracking(null);
        trackingRepo.deleteAll(trackingEvents);

        // 6. Finally, delete the request itself.
        repo.delete(request);
    }
}