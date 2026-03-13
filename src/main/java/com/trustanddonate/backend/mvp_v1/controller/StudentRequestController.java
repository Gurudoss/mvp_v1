package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.dto.response.StudentRequestResponse;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.FileStorageService;
import com.trustanddonate.backend.mvp_v1.service.RequestTrackingService;
import com.trustanddonate.backend.mvp_v1.service.StudentRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/student/request")
@PreAuthorize("hasRole('STUDENT')")
public class StudentRequestController {

    private final StudentRequestService service;
    private final RequestDocumentRepository documentRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;
    private final CurrentUserService currentUserService;
    private final UserRepository userRepo;

    public StudentRequestController(
            StudentRequestService service,
            RequestDocumentRepository documentRepo,
            FileStorageService fileStorageService,
            RequestTrackingService trackingService,
            CurrentUserService currentUserService,
            UserRepository userRepo
    ) {
        this.service = service;
        this.documentRepo = documentRepo;
        this.fileStorageService = fileStorageService;
        this.trackingService = trackingService;
        this.currentUserService = currentUserService;
        this.userRepo = userRepo;
    }

<<<<<<< HEAD
    // ================= CREATE REQUEST + DOCUMENTS =================
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createRequest(
            @RequestParam("amountRequested") BigDecimal amountRequested,
            @RequestParam("purpose") String purpose,
            @RequestParam("deadline") String deadline,
            @RequestParam(value = "file", required = false) MultipartFile[] files
    ) throws Exception {

=======
    // ✅ CREATE REQUEST
    @PostMapping("/request")
    public ResponseEntity<StudentRequestResponse> create(
            @Valid @RequestBody CreateRequestDto dto
    ) {
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        User student = currentUserService.getCurrentUser();

        CreateRequestDto dto = new CreateRequestDto();
        dto.setAmountRequested(amountRequested);
        dto.setPurpose(purpose);
        dto.setDeadline(LocalDate.parse(deadline));

        StudentRequest request = service.create(student, dto);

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

<<<<<<< HEAD
    // ================= MY REQUESTS =================
    @GetMapping
    public ResponseEntity<?> myRequests() {
=======
    //  VIEW MY REQUESTS (PAGINATED)
    @GetMapping("/requests")
    public ResponseEntity<Page<StudentRequestResponse>> myRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        //  HARD LIMIT (security)
        size = Math.min(size, 50);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005

        User student = currentUserService.getCurrentUser();

        return ResponseEntity.ok(
                service.getMyRequests(student, pageable)
                        .map(StudentRequestMapper::toStudent)
        );
    }

<<<<<<< HEAD
    // ================= SINGLE REQUEST =================
    @GetMapping("/{id}")
    public ResponseEntity<?> myRequest(@PathVariable Long id) {

=======
    //  VIEW SINGLE REQUEST (OWN ONLY)
    @GetMapping("/request/{id}")
    public ResponseEntity<StudentRequestResponse> myRequest(
            @PathVariable Long id
    ) {
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
        User student = currentUserService.getCurrentUser();

        StudentRequest req = service.getMyRequestById(id, student);

        return ResponseEntity.ok(StudentRequestMapper.toStudent(req));
    }

    // ================= TRACKING =================
    @GetMapping("/{id}/tracking")
    public ResponseEntity<?> myTracking(@PathVariable Long id) {

        User student = currentUserService.getCurrentUser();
        StudentRequest req = service.getMyRequestById(id, student);

        return ResponseEntity.ok(
                trackingService.getTracking(req)
        );
    }
<<<<<<< HEAD

    // ================= STUDENT RECEIPT UPLOAD (AFTER DISBURSE) =================
    @PostMapping(value = "/{id}/upload-receipt", consumes = "multipart/form-data")
    public ResponseEntity<?> uploadReceipt(
            @PathVariable Long id,
            @RequestParam("thankYouMessage") String thankYouMessage,
            @RequestParam("receipt") MultipartFile receipt
    ) throws Exception {

        User student = currentUserService.getCurrentUser();

        service.uploadReceipt(
                id,
                student,
                thankYouMessage,
                receipt
        );

        return ResponseEntity.ok(
                Map.of("message", "Receipt uploaded successfully")
        );
    }

    // ================= DELETE REQUEST =================
    @DeleteMapping("/{requestId}")
    public ResponseEntity<?> deleteRequest(
            @PathVariable Long requestId,
            Authentication authentication) {

        String email = authentication.getName();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        service.deleteRequest(requestId, user);

        return ResponseEntity.ok(java.util.Map.of("message", "Request deleted successfully"));
    }
}
=======
    // ✏️ EDIT REQUEST (DAY 33 IMMUTABILITY RULE)
@PatchMapping("/request/{id}")
public ResponseEntity<StudentRequestResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody CreateRequestDto dto
) {
    User student = currentUserService.getCurrentUser();

    return ResponseEntity.ok(
            StudentRequestMapper.toStudent(
                    service.update(id, student, dto)
            )
    );
}

}
>>>>>>> ca57e1de262be0bb521f6bb246e805e9c12aa005
