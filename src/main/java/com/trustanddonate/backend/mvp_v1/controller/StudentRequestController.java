package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.FileStorageService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;
import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentRequestController {

    private final StudentRequestService service;
    private final RequestDocumentRepository documentRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;
    private final CurrentUserService currentUserService;

    public StudentRequestController(
            StudentRequestService service,
            RequestDocumentRepository documentRepo,
            FileStorageService fileStorageService,
            RequestTrackingService trackingService,
            CurrentUserService currentUserService
    ) {
        this.service = service;
        this.documentRepo = documentRepo;
        this.fileStorageService = fileStorageService;
        this.trackingService = trackingService;
        this.currentUserService = currentUserService;
    }

    // ================= CREATE REQUEST + DOCUMENTS =================
    @PostMapping(value = "/request", consumes = "multipart/form-data")
    public ResponseEntity<?> createRequest(
            @RequestParam("amountRequested") BigDecimal amountRequested,
            @RequestParam("purpose") String purpose,
            @RequestParam("deadline") String deadline,
            @RequestParam(value = "file", required = false) MultipartFile[] files
    ) throws Exception {

        // ⭐ ALWAYS GET LOGGED IN USER THIS WAY
        User student = currentUserService.getCurrentUser();

        // build DTO
        CreateRequestDto dto = new CreateRequestDto();
        dto.setAmountRequested(amountRequested);
        dto.setPurpose(purpose);
        dto.setDeadline(LocalDate.parse(deadline));

        // 1️⃣ create request
        StudentRequest request = service.create(student, dto);

        // 2️⃣ save uploaded documents
        if (files != null && files.length > 0) {
            for (MultipartFile file : files) {

                String savedName = fileStorageService.saveFile(file);

                RequestDocument doc = new RequestDocument();
                doc.setRequest(request);
                doc.setFileName(file.getOriginalFilename());
                doc.setFileType(file.getContentType());
                doc.setFilePath(savedName);

                documentRepo.save(doc);
            }
        }

        return ResponseEntity.ok(StudentRequestMapper.toStudent(request));
    }

    // ================= MY REQUESTS =================
    @GetMapping("/requests")
public ResponseEntity<?> myRequests() {

    User student = currentUserService.getCurrentUser();

    return ResponseEntity.ok(
            service.getMyRequests(student)
                    .stream()
                    .map(StudentRequestMapper::toStudent)
                    .toList()
    );
}


    // ================= SINGLE REQUEST =================
    @GetMapping("/request/{id}")
public ResponseEntity<?> myRequest(@PathVariable Long id) {

    User student = currentUserService.getCurrentUser();

    StudentRequest req = service.getMyRequestById(id, student);

    return ResponseEntity.ok(StudentRequestMapper.toStudent(req));
}


    // ================= TRACKING =================
    @GetMapping("/request/{id}/tracking")
    public ResponseEntity<?> myTracking(@PathVariable Long id) {
        User student = currentUserService.getCurrentUser();
        StudentRequest req = service.getMyRequestById(id, student);
        return ResponseEntity.ok(trackingService.getTracking(req));
    }

    // STEP 5: Submit completion proof
    @PostMapping(value = "/request/{requestId}/complete", consumes = "multipart/form-data")
    public ResponseEntity<?> submitCompletionProof(
            @PathVariable Long requestId,
            @RequestParam("thankYouMessage") String thankYouMessage,
            @RequestParam(value = "feeReceipt", required = false) MultipartFile feeReceipt,
            @RequestParam(value = "admissionProof", required = false) MultipartFile admissionProof
    ) throws Exception {
        User student = currentUserService.getCurrentUser();
        service.submitCompletionProof(requestId, student, thankYouMessage, feeReceipt, admissionProof);
        return ResponseEntity.ok(Map.of("message", "Completion proof submitted successfully."));
    }
}
