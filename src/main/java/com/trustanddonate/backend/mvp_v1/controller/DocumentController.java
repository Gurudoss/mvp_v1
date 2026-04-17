package com.trustanddonate.backend.mvp_v1.controller;

import com.trustanddonate.backend.mvp_v1.dto.response.ApiResponse;
import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import com.trustanddonate.backend.mvp_v1.model.RequestDocumentType;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.model.User;
import com.trustanddonate.backend.mvp_v1.repository.RequestDocumentRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.service.CurrentUserService;
import com.trustanddonate.backend.mvp_v1.service.FileStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/student/documents")
@PreAuthorize("hasRole('STUDENT')")   // ✅ FIX: was missing security
public class DocumentController {

    private final FileStorageService storage;
    private final StudentRequestRepository requestRepo;
    private final RequestDocumentRepository docRepo;
    private final CurrentUserService currentUserService;

    public DocumentController(
            FileStorageService storage,
            StudentRequestRepository requestRepo,
            RequestDocumentRepository docRepo,
            CurrentUserService currentUserService
    ) {
        this.storage = storage;
        this.requestRepo = requestRepo;
        this.docRepo = docRepo;
        this.currentUserService = currentUserService;
    }

    // ✅ UPLOAD DOCUMENT
    @PostMapping("/{requestId}/upload")
    public ResponseEntity<?> upload(
            @PathVariable Long requestId,
            @RequestParam("file") MultipartFile file
    ) throws Exception {
        User user = currentUserService.getCurrentUser();

        StudentRequest request = requestRepo.findByIdAndStudent(requestId, user)
                .orElseThrow(() -> new RuntimeException("Request not found or not yours"));

        String savedName = storage.saveFile(file);

        RequestDocument doc = new RequestDocument();
        doc.setRequest(request);
        doc.setDocType(RequestDocumentType.APPLICATION_DOC);
        doc.setFileName(file.getOriginalFilename());
        doc.setFileType(file.getContentType());
        doc.setFilePath(savedName);
        docRepo.save(doc);

        return ResponseEntity.ok(Map.of("message", "Document uploaded"));
    }

    // ✅ GET DOCUMENTS — returns DTO list matching frontend: { id, fileName, fileUrl }
    @GetMapping("/{requestId}")
    public ResponseEntity<?> getDocuments(@PathVariable Long requestId) {
        User user = currentUserService.getCurrentUser();

        requestRepo.findByIdAndStudent(requestId, user)
                .orElseThrow(() -> new RuntimeException("Request not found or not yours"));

        List<Map<String, Object>> docs = docRepo.findByRequestId(requestId).stream()
                .map(doc -> Map.<String, Object>of(
                        "id", doc.getId(),
                        "fileName", doc.getFileName(),
                        "fileUrl", doc.getFilePath()
                ))
                .toList();

        return ResponseEntity.ok(ApiResponse.success(docs, "Documents fetched"));
    }
}