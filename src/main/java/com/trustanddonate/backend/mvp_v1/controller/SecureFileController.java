package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.*;
import com.trustanddonate.backend.mvp_v1.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/files")
public class SecureFileController {

    private final FileStorageService storageService;
    private final RequestDocumentRepository docRepo;
    private final StudentRequestRepository requestRepo;
    private final DonationRepository donationRepo;
    private final UserRepository userRepo;

    public SecureFileController(FileStorageService storageService, RequestDocumentRepository docRepo, StudentRequestRepository requestRepo, DonationRepository donationRepo, UserRepository userRepo) {
        this.storageService = storageService;
        this.docRepo = docRepo;
        this.requestRepo = requestRepo;
        this.donationRepo = donationRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/{fileName:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String fileName) {
        // 1. Authenticate (Get current user if logged in)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUserEmail = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) 
                                  ? auth.getName() : null;
        
        User currentUser = null;
        if (currentUserEmail != null) {
            currentUser = userRepo.findByEmail(currentUserEmail).orElse(null);
        }
        boolean isAdmin = currentUser != null && currentUser.getRole() == Role.ADMIN;

        // 2. Check Permissions (IDOR Protection)
        if (!isAuthorized(fileName, currentUser, isAdmin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // 3. Serve File
        Resource file = storageService.loadFileAsResource(fileName);
        String contentType = "application/octet-stream";
        try {
            // Try to determine content type dynamically, or fallback to default
            if (fileName.toLowerCase().endsWith(".pdf")) contentType = "application/pdf";
            else if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")) contentType = "image/jpeg";
            else if (fileName.toLowerCase().endsWith(".png")) contentType = "image/png";
        } catch (Exception ignored) {}

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }

    private boolean isAuthorized(String fileName, User user, boolean isAdmin) {
        // 👑 Admins can see everything.
        if (isAdmin) return true;

        // The order matters. We check the most specific file types first.
        // A single file path should only ever match one of these conditions.
        if (isAuthorizedForRequestDocument(fileName, user)) return true;
        if (isAuthorizedForDonationScreenshot(fileName, user)) return true;
        if (isAuthorizedForCompletionReceipt(fileName, user)) return true;
        if (isAuthorizedForProfilePhoto(fileName, user)) return true;
        if (isAuthorizedForFeeStructure(fileName, user)) return true;
        if (isAuthorizedForCollegeNotice(fileName, user)) return true;

        // 4. Fallback: If file exists on disk but is not linked in DB (Orphaned file), deny access.
        return false;
    }

    /**
     * Checks authorization for a student's supporting documents (e.g., ID card, fee structure).
     * STRATEGY: Private. Only the Student who owns the request can see these.
     */
    private boolean isAuthorizedForRequestDocument(String fileName, User user) {
        Optional<RequestDocument> docOpt = docRepo.findByFilePath(fileName);
        if (docOpt.isEmpty()) return false;

        RequestDocument doc = docOpt.get();
        return user != null && doc.getRequest().getStudent().getId().equals(user.getId());
    }

    /**
     * Checks authorization for a donor's payment proof screenshot.
     * STRATEGY: Private. Only the Donor who made the donation can see it.
     */
    private boolean isAuthorizedForDonationScreenshot(String fileName, User user) {
        Optional<Donation> donationOpt = donationRepo.findByPaymentScreenshotPath(fileName);
        if (donationOpt.isEmpty()) return false;

        Donation donation = donationOpt.get();
        // Anonymous donors cannot see their file after upload if they didn't log in.
        return user != null && donation.getDonor() != null && donation.getDonor().getId().equals(user.getId());
    }

    /**
     * Checks authorization for the final fee receipt uploaded upon request completion.
     * STRATEGY: Public if the request is COMPLETED (for transparency), otherwise private to the Student.
     */
    private boolean isAuthorizedForCompletionReceipt(String fileName, User user) {
        Optional<StudentRequest> requestOpt = requestRepo.findByFeeReceiptPath(fileName);
        if (requestOpt.isEmpty()) return false;

        StudentRequest req = requestOpt.get();
        // Allow public access if the request is completed (transparency proof).
        if (req.getStatus() == RequestStatus.COMPLETED) {
            return true;
        }
        // Otherwise, only the student who owns the request can see it before completion.
        return user != null && req.getStudent().getId().equals(user.getId());
    }

    /**
     * Checks authorization for the student's profile photo.
     * STRATEGY: Public if the request is VERIFIED (Transparency), otherwise private.
     */
    private boolean isAuthorizedForProfilePhoto(String fileName, User user) {
        // Note: Ensure StudentRequestRepository has findByProfilePhotoPath defined.
        Optional<StudentRequest> requestOpt = requestRepo.findByProfilePhotoPath(fileName);
        if (requestOpt.isEmpty()) return false;

        StudentRequest req = requestOpt.get();

        boolean isPublic = req.getStatus() == RequestStatus.VERIFIED || req.getStatus() == RequestStatus.FUNDED || req.getStatus() == RequestStatus.DISBURSED || req.getStatus() == RequestStatus.COMPLETED;
        return isPublic || (user != null && req.getStudent().getId().equals(user.getId()));
    }

    /**
     * Checks authorization for the fee structure document.
     * STRATEGY: Private. Only the Student and Admin can see this.
     */
    private boolean isAuthorizedForFeeStructure(String fileName, User user) {
        // Note: Ensure StudentRequestRepository has findByFeeStructurePath defined.
        Optional<StudentRequest> requestOpt = requestRepo.findByFeeStructurePath(fileName);
        if (requestOpt.isEmpty()) return false;

        StudentRequest req = requestOpt.get();
        return user != null && req.getStudent().getId().equals(user.getId());
    }

    /**
     * Checks authorization for the college notice / fee portal receipt.
     * STRATEGY: Private. Only the Student and Admin can see this.
     */
    private boolean isAuthorizedForCollegeNotice(String fileName, User user) {
        // Note: Ensure StudentRequestRepository has findByCollegeNoticePath defined.
        Optional<StudentRequest> requestOpt = requestRepo.findByCollegeNoticePath(fileName);
        if (requestOpt.isEmpty()) return false;

        StudentRequest req = requestOpt.get();
        return user != null && req.getStudent().getId().equals(user.getId());
    }
}