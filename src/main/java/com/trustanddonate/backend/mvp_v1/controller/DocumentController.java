package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.service.FileStorageService;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.UserRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/student/documents")
public class DocumentController {

    private final FileStorageService storage;
    private final StudentRequestRepository requestRepo;
    private final RequestDocumentRepository docRepo;
    private final UserRepository userRepo;

    public DocumentController(
            FileStorageService storage,
            StudentRequestRepository requestRepo,
            RequestDocumentRepository docRepo,
            UserRepository userRepo) {
        this.storage = storage;
        this.requestRepo = requestRepo;
        this.docRepo = docRepo;
        this.userRepo = userRepo;
    }

    @PostMapping("/{requestId}/upload")
    public ResponseEntity<?> upload(
            @PathVariable Long requestId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) throws Exception {

        String email = authentication.getName();

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentRequest request =
                requestRepo.findByIdAndStudent(requestId, user)
                .orElseThrow(() -> new RuntimeException("Not your request"));

        String savedName = storage.saveFile(file);

        RequestDocument doc = new RequestDocument();
        doc.setRequest(request);
        doc.setFileName(file.getOriginalFilename());
        doc.setFileType(file.getContentType());
        doc.setFilePath(savedName);

        docRepo.save(doc);

        return ResponseEntity.ok(
                java.util.Map.of("message", "Document uploaded")
        );
    }

    // 🔒 FIXED: Added ownership check to prevent IDOR vulnerability
    @GetMapping("/{requestId}")
    public List<RequestDocument> getDocuments(
            @PathVariable Long requestId,
            Authentication authentication) {

        // Get current user
        String email = authentication.getName();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify the request belongs to this user (prevent IDOR)
        StudentRequest request = requestRepo.findByIdAndStudent(requestId, user)
                .orElseThrow(() -> new RuntimeException("Not your request"));

        // Return documents only for verified request
        return docRepo.findByRequestId(requestId);
    }
}
