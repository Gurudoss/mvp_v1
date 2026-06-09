package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.response.ApiResponse;
import com.trustanddonate.backend.mvp_v1.dto.*;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.model.RequestDocumentType;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.service.*;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentRequestController {

    private final StudentRequestService service;
    private final RequestTrackingService trackingService;
    private final CurrentUserService currentUserService;

    public StudentRequestController(
            StudentRequestService service,
            RequestTrackingService trackingService,
            CurrentUserService currentUserService
    ) {
        this.service = service;
        this.trackingService = trackingService;
        this.currentUserService = currentUserService;
    }

    //CREATE REQUEST
    @PostMapping("/request")
public ResponseEntity<?> createRequest(@RequestBody CreateRequestDto dto) {

    User student = currentUserService.getCurrentUser();

    return ResponseEntity.ok(
            ApiResponse.success(
                    service.create(student,dto),
                    "Request created"
            )
    );
}

     @PostMapping("/request/{id}/details")
public ResponseEntity<?> completeDetails(
        @PathVariable Long id,
        @RequestBody CompleteDetailsDto dto
) {
    User student = currentUserService.getCurrentUser();

    service.completeDetails(id, student, dto);

    return ResponseEntity.ok(ApiResponse.success(null, "Details added"));
}

        // ✅ STEP 3: DOCUMENT UPLOAD
   @PostMapping(value = "/request/{id}/documents", consumes = "multipart/form-data")
public ResponseEntity<?> uploadDocuments(
        @PathVariable Long id,
        @RequestParam(required = false) MultipartFile collegeIdDoc,
        @RequestParam(required = false) MultipartFile admissionLetterDoc,
        @RequestParam(required = false) MultipartFile feeReceiptDoc
) throws Exception {
    User student = currentUserService.getCurrentUser();

    service.uploadDocuments(id, student, collegeIdDoc, admissionLetterDoc, feeReceiptDoc);

    return ResponseEntity.ok(ApiResponse.success(null, "Documents uploaded"));
}

    @GetMapping("/request")
public ResponseEntity<?> myRequests() {
    User student = currentUserService.getCurrentUser();
    List<StudentRequest> requests = service.getMyRequests(student, Pageable.unpaged()).getContent();
    return ResponseEntity.ok(ApiResponse.success(
            requests.stream().map(StudentRequestMapper::toStudentList).toList(), // ✅ list mapper
            "Fetched successfully"
    ));
}

    // ✅ SINGLE REQUEST
    @GetMapping("/request/{id}")
    public ResponseEntity<?> myRequest(@PathVariable Long id) {
        User student = currentUserService.getCurrentUser();
        StudentRequest req = service.getMyRequestById(id, student);
        return ResponseEntity.ok(ApiResponse.success(StudentRequestMapper.toStudent(req), "Fetched successfully"));
    }

    // ✅ TRACKING
    @GetMapping("/request/{id}/tracking")
    public ResponseEntity<?> myTracking(@PathVariable Long id) {
        User student = currentUserService.getCurrentUser();
        StudentRequest req = service.getMyRequestById(id, student);
        return ResponseEntity.ok(ApiResponse.success(trackingService.getTracking(req), "Tracking fetched"));
    }

    // ✅ COMPLETE REQUEST — student uploads fee receipt after PAYMENT_CONFIRMED
    @PostMapping(value = "/request/{id}/complete", consumes = "multipart/form-data")
    public ResponseEntity<?> completeRequest(
            @PathVariable Long id,
            @RequestParam("completionMessage") String completionMessage,
            @RequestParam("completionDocs") List<MultipartFile> completionDocs
    ) throws Exception {
        User student = currentUserService.getCurrentUser();
        service.uploadReceipt(id, student, completionMessage, completionDocs);
        return ResponseEntity.ok(ApiResponse.success(null, "Completion submitted successfully"));
    }

    // ✅ DELETE REQUEST
    @DeleteMapping("/request/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
        User student = currentUserService.getCurrentUser();
        service.deleteRequest(id, student);
        return ResponseEntity.ok(ApiResponse.success(null, "Request deleted"));
    }

    // ── HELPER ──────────────────────────────────────────────────────────────
    
}