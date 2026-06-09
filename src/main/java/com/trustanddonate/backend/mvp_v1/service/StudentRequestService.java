package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.CompleteDetailsDto;
import com.trustanddonate.backend.mvp_v1.exception.NotFoundException;
import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import com.trustanddonate.backend.mvp_v1.service.guard.RequestStateGuard;
import com.trustanddonate.backend.mvp_v1.service.priority.UrgencyCalculator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

    // ✅ CREATE REQUEST
    public StudentRequest create(User student, CreateRequestDto dto) {

    // ✅ Check profile exists
    profileRepo.findByUserId(student.getId())
            .orElseThrow(() -> new IllegalStateException("Please complete your student profile first."));


    // ✅ Build entity
    StudentRequest req = new StudentRequest();
    req.setStudent(student);
    if (dto.getAmountRequested() != null)
    req.setAmountRequested(dto.getAmountRequested());

if (dto.getPurpose() != null)
    req.setPurpose(dto.getPurpose());

if (dto.getDeadline() != null) {
    if (dto.getDeadline().isBefore(LocalDate.now())) {
        throw new IllegalArgumentException("Deadline cannot be in the past.");
    }
    req.setDeadline(dto.getDeadline());
    req.setUrgency(UrgencyCalculator.calculate(dto.getDeadline()));
}

    req.setStatus(RequestStatus.CREATED);
    req.setFundedAmount(java.math.BigDecimal.ZERO);
    

    // ✅ Save correct object
    StudentRequest saved = repo.save(req);

    trackingService.track(saved, RequestStatus.CREATED, "STUDENT", "Request submitted by student");

    return saved;
}private String saveDocument(StudentRequest request, MultipartFile file, String description) throws Exception {
        if (file != null && !file.isEmpty()) {
            String savedName = fileStorageService.saveFile(file);
            RequestDocument doc = new RequestDocument();
            doc.setRequest(request);
            doc.setDocType(RequestDocumentType.APPLICATION_DOC);
            doc.setFileName(description + " - " + file.getOriginalFilename());
            doc.setFileType(file.getContentType());
            doc.setFilePath(savedName);
            docRepo.save(doc);
            return savedName;
        }
        return null;
    }

    // ✅ MY REQUESTS LIST — JOIN FETCH student so mapper can read studentName/studentEmail
    @Transactional(readOnly = true)
    public Page<StudentRequest> getMyRequests(User student, Pageable pageable) {
        return repo.findByStudentWithUser(student, pageable); // ✅ was findByStudent
    }

    // ✅ SINGLE REQUEST — loads documents eagerly for ViewRequest page
    public StudentRequest getMyRequestById(Long id, User student) {
        return repo.findByIdAndStudentWithDocuments(id, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));
    }

    // ✅ EDIT REQUEST — only CREATED status
    public StudentRequest update(Long requestId, User student, CreateRequestDto dto) {
        StudentRequest req = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));

        if (req.getStatus() != RequestStatus.CREATED) {
            throw new IllegalStateException("Only CREATED requests can be edited.");
        }

        req.setAmountRequested(dto.getAmountRequested());
        req.setPurpose(dto.getPurpose());
        req.setDeadline(dto.getDeadline());

        return repo.save(req);
    }

    public void completeDetails(Long id, User student, CompleteDetailsDto dto) {

    StudentRequest req = repo.findByIdAndStudent(id, student)
            .orElseThrow(() -> new NotFoundException("Request not found or access denied"));

    if (req.getStatus() != RequestStatus.CREATED) {
        throw new IllegalStateException("Details can only be added to CREATED requests.");
    }

    // set details
    req.setCollegeName(dto.getCollegeName());
    req.setCourse(dto.getCourse());
    req.setYear(dto.getYear());
    req.setStudentIdNumber(dto.getStudentIdNumber());
    req.setGuardianName(dto.getParentName());
    req.setGuardianPhoneNumber(dto.getParentPhoneNumber());
    // 🔥 PAYMENT VALIDATION + SAVE

if ("UPI".equals(dto.getPaymentType())) {
    if (dto.getUpiId() == null || dto.getUpiId().isBlank()) {
        throw new RuntimeException("UPI ID required");
    }
    req.setUpiId(dto.getUpiId());
}

else if ("BANK".equals(dto.getPaymentType())) {
    if (dto.getAccountName() == null ||
        dto.getAccountNumber() == null ||
        dto.getIfsc() == null ||
        dto.getBankName() == null) {
        throw new RuntimeException("Complete bank details required");
    }

    req.setAccountName(dto.getAccountName());
    req.setAccountNumber(dto.getAccountNumber());
    req.setIfsc(dto.getIfsc());
    req.setBankName(dto.getBankName());
}

else if ("LINK".equals(dto.getPaymentType())) {
    if (dto.getPaymentLink() == null || dto.getPaymentLink().isBlank()) {
        throw new RuntimeException("Payment link required");
    }

    req.setPaymentLink(dto.getPaymentLink());
}

else {
    throw new RuntimeException("Invalid payment type");
}

// 🔥 SAVE TYPE
req.setPaymentType(dto.getPaymentType());

    // 🔥 THIS IS WHERE YOU SET IT
    req.setStatus(RequestStatus.READY_FOR_REVIEW);

    repo.save(req);

    trackingService.track(req, RequestStatus.READY_FOR_REVIEW, "STUDENT", "Details completed by student");
}

    public void uploadDocuments(
        Long id,
        User student,
        MultipartFile collegeIdDoc,
        MultipartFile admissionLetterDoc,
        MultipartFile feeReceiptDoc
) throws Exception {

    StudentRequest req = repo.findById(id)
            .orElseThrow(() -> new RuntimeException("Request not found"));

    saveDocument(req, collegeIdDoc, "College ID");
    saveDocument(req, admissionLetterDoc, "Admission Letter");
    saveDocument(req, feeReceiptDoc, "Fee Receipt");

    repo.save(req);
}

    // ✅ UPLOAD COMPLETION RECEIPT — called after PAYMENT_CONFIRMED
    @Transactional
    public StudentRequest uploadReceipt(
            Long requestId,
            User student,
            String message,
            List<MultipartFile> receipts
    ) throws Exception {

        StudentRequest req = repo.findByIdAndStudent(requestId, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));

        if (req.getStatus() != RequestStatus.PAYMENT_CONFIRMED) {
            throw new IllegalStateException("Cannot complete before payment is confirmed by admin.");
        }

        for (MultipartFile file : receipts) {
            String path = fileStorageService.saveFile(file);

            RequestDocument doc = new RequestDocument();
            doc.setRequest(req);
            doc.setDocType(RequestDocumentType.COMPLETION_PROOF);
            doc.setFileName(file.getOriginalFilename());
            doc.setFileType(file.getContentType());
            doc.setFilePath(path);
            docRepo.save(doc);

            req.setFeeReceiptPath(path);
        }

        req.setCompletionMessage(message);
        req.setCompletedBy("Student");
        req.setStatus(RequestStatus.COMPLETED);
        req.setCompletedAt(LocalDateTime.now());

        StudentRequest saved = repo.save(req);

        trackingService.track(saved, RequestStatus.COMPLETED, "STUDENT", "Fee receipt uploaded by student");

        return saved;
    }

    // ✅ DELETE REQUEST — only CREATED status allowed
    @Transactional
    public void deleteRequest(Long requestId, User student) {
        StudentRequest request = repo.findByIdAndStudentWithDocuments(requestId, student)
                .orElseThrow(() -> new NotFoundException("Request not found or access denied"));

        RequestStateGuard.ensureCanDelete(request.getStatus());

        if (request.getDocuments() != null) {
            request.getDocuments().forEach(doc -> fileStorageService.deleteFile(doc.getFilePath()));
        }

        repo.delete(request);
    }
}