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
import java.util.List;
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
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createRequest(
            // 🧾 Section 1: Education Details
            @RequestParam("collegeName") String collegeName,
            @RequestParam("course") String course,
            @RequestParam("year") String year,
            @RequestParam("registerNumber") String registerNumber,
            
            // 💰 Section 2: Fee Details
            @RequestParam("amountRequested") BigDecimal amountRequested,
            @RequestParam("deadline") String deadline,

            // 📖 Section 3: Reason (Short Story)
            @RequestParam("purpose") String purpose,

            // ✅ Section 5: Declaration
            @RequestParam("declarationConfirmed") boolean declarationConfirmed,
            
            // 📂 Section 4: Upload Documents
            @RequestParam(value = "file", required = false) MultipartFile[] files
    ) throws Exception {

        User student = currentUserService.getCurrentUser();

        if (!declarationConfirmed) {
            throw new IllegalArgumentException("You must confirm the declaration to submit a request.");
        }

        StudentRequest reqData = new StudentRequest();
        reqData.setCollegeName(collegeName);
        reqData.setCourse(course);
        reqData.setYear(year);
        reqData.setStudentIdNumber(registerNumber);
        reqData.setAmountRequested(amountRequested);
        reqData.setDeadline(LocalDate.parse(deadline));
        reqData.setPurpose(purpose);
        reqData.setDeclarationConfirmed(declarationConfirmed);

        StudentRequest request = service.create(student, reqData);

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
    @GetMapping
    public ResponseEntity<?> myRequests() {

        User student = currentUserService.getCurrentUser();
        // Note: The service method getMyRequests returns a Page, but this endpoint returns a List.
        // This might be intentional for a simple "get all" endpoint.
        // For pagination support, you would need to adjust the service call and response.
        List<StudentRequest> requests = service.getMyRequests(student, org.springframework.data.domain.Pageable.unpaged()).getContent();
        
        return ResponseEntity.ok(requests.stream().map(StudentRequestMapper::toStudent).toList());
    }

    // ================= SINGLE REQUEST =================
    @GetMapping("/{id}")
    public ResponseEntity<?> myRequest(@PathVariable Long id) {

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
    public ResponseEntity<?> deleteRequest(@PathVariable Long requestId) {
        User student = currentUserService.getCurrentUser();

        service.deleteRequest(requestId, student);

        return ResponseEntity.ok(java.util.Map.of("message", "Request deleted successfully"));
    }
}