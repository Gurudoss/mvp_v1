package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.CreateRequestDto;
import com.trustanddonate.backend.mvp_v1.mapper.StudentRequestMapper;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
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

    // ================= CREATE REQUEST + DOCUMENTS =================
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createRequest(
            // Basic Info
            @RequestParam(value = "age", required = false) Integer age,

            // 🧾 Section 1: Education Details
            @RequestParam("collegeName") String collegeName,
            @RequestParam("course") String course,
            @RequestParam("year") String year,
            @RequestParam("studentIdNumber") String studentIdNumber,

            // Family Info
            @RequestParam(value = "parentName", required = false) String parentName,
            @RequestParam(value = "parentPhoneNumber", required = false) String parentPhoneNumber,
            
            // 💰 Section 2: Fee Details
            @RequestParam(value = "totalFees", required = false) BigDecimal totalFees,
            @RequestParam("amountNeeded") BigDecimal amountNeeded, // Frontend sends this key
            @RequestParam("deadline") String deadline,

            // 📖 Section 3: Story
            @RequestParam(value = "familyBackground", required = false) String familyBackground,
            @RequestParam("purpose") String purpose,
            @RequestParam(value = "consequence", required = false) String consequence,

            // ✅ Section 5: Verification & Payment
            @RequestParam(value = "collegeWebsite", required = false) String collegeWebsite,
            @RequestParam(value = "collegeContactNumber", required = false) String collegeContactNumber,
            @RequestParam(value = "collegePaymentType", required = false) String collegePaymentType,
            @RequestParam(value = "collegePaymentDetails", required = false) String collegePaymentDetails,
            @RequestParam(value = "linkedInProfile", required = false) String linkedInProfile,
            @RequestParam(value = "contactConsent", defaultValue = "false") boolean contactConsent,
            
            // 📂 Section 4: Upload Documents
            @RequestParam(value = "feeStructureDoc", required = false) MultipartFile feeStructureDoc, // React sends feeStructureDoc
            @RequestParam(value = "collegeIdCard", required = false) MultipartFile collegeIdCard,
            @RequestParam(value = "admissionLetterDoc", required = false) MultipartFile admissionLetterDoc, // React sends admissionLetterDoc
            @RequestParam(value = "previousFeeReceiptDoc", required = false) MultipartFile previousFeeReceiptDoc
    ) throws Exception {

        User student = currentUserService.getCurrentUser();

        StudentRequest reqData = new StudentRequest();
        
        // Map Fields
        reqData.setAge(age);
        reqData.setCollegeName(collegeName);
        reqData.setCourse(course);
        reqData.setYear(year);
        reqData.setStudentIdNumber(studentIdNumber);
        
        // Mapping Frontend 'parent' fields to Backend 'guardian' fields
        reqData.setGuardianName(parentName);
        reqData.setGuardianPhoneNumber(parentPhoneNumber);
        
        reqData.setTotalFees(totalFees);
        reqData.setAmountRequested(amountNeeded);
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
        reqData.setLinkedInProfile(linkedInProfile);
        reqData.setContactConsent(contactConsent);
        
        // Auto-confirm declaration if submitted via this API (as per frontend logic)
        reqData.setDeclarationConfirmed(true);

        StudentRequest request = service.create(student, reqData);

        // Helper to save document
        // The frontend treats 'feeStructureDoc' as "College Notice / Fees Portal Receipt"
        // So we save it as the fee structure (required) AND potentially use it as the college notice path if that's the logic.
        // For now, mapping it to the standard Fee Structure document type.
        String feeStructurePath = saveDocument(request, feeStructureDoc, "College Notice / Fee Structure");
        saveDocument(request, collegeIdCard, "College ID Card");
        saveDocument(request, admissionLetterDoc, "Admission Letter");
        saveDocument(request, previousFeeReceiptDoc, "Previous Fee Receipt");
        
        if (feeStructurePath != null) {
            request.setFeeStructurePath(feeStructurePath);
            // If this doc also serves as the "College Notice" proof for verification, set that too:
            request.setCollegeNoticePath(feeStructurePath); 
            requestRepo.save(request);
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
    
    private String saveDocument(StudentRequest request, MultipartFile file, String description) throws Exception {
        if (file != null && !file.isEmpty()) {
            String savedName = fileStorageService.saveFile(file);
            RequestDocument doc = new RequestDocument();
            doc.setRequest(request);
            doc.setFileName(description + " - " + file.getOriginalFilename());
            doc.setFileType(file.getContentType());
            doc.setFilePath(savedName);
            documentRepo.save(doc);
            return savedName;
        }
        return null;
    }
}