package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.response.ApiResponse;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.model.RequestDocumentType;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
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
    private final RequestDocumentRepository documentRepo;
    private final FileStorageService fileStorageService;
    private final RequestTrackingService trackingService;
    private final CurrentUserService currentUserService;
    private final StudentRequestRepository requestRepo;

    public StudentRequestController(
            StudentRequestService service,
            RequestDocumentRepository documentRepo,
            FileStorageService fileStorageService,
            RequestTrackingService trackingService,
            CurrentUserService currentUserService,
            StudentRequestRepository requestRepo
    ) {
        this.service = service;
        this.documentRepo = documentRepo;
        this.fileStorageService = fileStorageService;
        this.trackingService = trackingService;
        this.currentUserService = currentUserService;
        this.requestRepo = requestRepo;
    }

    // ✅ CREATE REQUEST
    @PostMapping(value = "/request", consumes = "multipart/form-data")
    public ResponseEntity<?> createRequest(
            @RequestParam(value = "age", required = false) Integer age,

            @RequestParam("collegeName") String collegeName,
            @RequestParam("course") String course,
            @RequestParam("year") String year,
            @RequestParam("studentIdNumber") String studentIdNumber,

            @RequestParam(value = "parentName", required = false) String parentName,
            @RequestParam(value = "parentPhoneNumber", required = false) String parentPhoneNumber,

            @RequestParam(value = "totalFees", required = false) BigDecimal totalFees,
            @RequestParam("amountRequested") BigDecimal amountRequested,
            @RequestParam("deadline") String deadline,

            @RequestParam(value = "familyBackground", required = false) String familyBackground,
            @RequestParam("purpose") String purpose,
            @RequestParam(value = "consequence", required = false) String consequence,

            @RequestParam(value = "collegeWebsite", required = false) String collegeWebsite,
            @RequestParam(value = "collegeContactNumber", required = false) String collegeContactNumber,
            @RequestParam(value = "collegePaymentType", required = false) String collegePaymentType,
            @RequestParam(value = "collegePaymentDetails", required = false) String collegePaymentDetails,
            @RequestParam(value = "contactConsent", defaultValue = "false") boolean contactConsent,

            // ✅ FIX: "collegeIdDoc" matches frontend FormData key exactly (was "collegeIdCard")
            @RequestParam(value = "feeStructureDoc", required = false) MultipartFile feeStructureDoc,
            @RequestParam(value = "collegeIdDoc", required = false) MultipartFile collegeIdDoc,
            @RequestParam(value = "admissionLetterDoc", required = false) MultipartFile admissionLetterDoc,
            @RequestParam(value = "previousFeeReceiptDoc", required = false) MultipartFile previousFeeReceiptDoc
    ) throws Exception {

        User student = currentUserService.getCurrentUser();

        StudentRequest reqData = new StudentRequest();
        reqData.setAge(age);
        reqData.setCollegeName(collegeName);
        reqData.setCourse(course);
        reqData.setYear(year);
        reqData.setStudentIdNumber(studentIdNumber);

        // Frontend sends "parentName" / "parentPhoneNumber" → maps to guardian fields
        reqData.setGuardianName(parentName);
        reqData.setGuardianPhoneNumber(parentPhoneNumber);

        reqData.setTotalFees(totalFees);
        reqData.setAmountRequested(amountRequested);

        try {
            reqData.setDeadline(LocalDate.parse(deadline));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid deadline format. Expected YYYY-MM-DD.");
        }

        reqData.setFamilyBackground(familyBackground);
        reqData.setPurpose(purpose);
        reqData.setConsequence(consequence);

        reqData.setCollegeWebsite(collegeWebsite);
        reqData.setCollegeContactNumber(collegeContactNumber);
        reqData.setCollegePaymentType(collegePaymentType);
        reqData.setCollegePaymentDetails(collegePaymentDetails);
        reqData.setContactConsent(contactConsent);
        reqData.setDeclarationConfirmed(true);

        StudentRequest savedRequest = service.create(student, reqData);

        // Save documents
        String feeStructurePath = saveDocument(savedRequest, feeStructureDoc, "College Notice / Fee Structure");
        saveDocument(savedRequest, collegeIdDoc, "College ID Card");
        saveDocument(savedRequest, admissionLetterDoc, "Admission Letter");
        saveDocument(savedRequest, previousFeeReceiptDoc, "Previous Fee Receipt");

        if (feeStructurePath != null) {
            savedRequest.setFeeStructurePath(feeStructurePath);
            savedRequest.setCollegeNoticePath(feeStructurePath);
            requestRepo.save(savedRequest);
        }

        return ResponseEntity.ok(ApiResponse.success(StudentRequestMapper.toStudent(savedRequest), "Request created"));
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
    private String saveDocument(StudentRequest request, MultipartFile file, String description) throws Exception {
        if (file != null && !file.isEmpty()) {
            String savedName = fileStorageService.saveFile(file);
            RequestDocument doc = new RequestDocument();
            doc.setRequest(request);
            doc.setDocType(RequestDocumentType.APPLICATION_DOC);
            doc.setFileName(description + " - " + file.getOriginalFilename());
            doc.setFileType(file.getContentType());
            doc.setFilePath(savedName);
            documentRepo.save(doc);
            return savedName;
        }
        return null;
    }
}