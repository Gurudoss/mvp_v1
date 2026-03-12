package com.trustanddonate.backend.mvp_v1.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    // Use a path relative to the user's home directory for better portability.
    @Value("${file.upload.dir:${user.home}/trust-and-donate-uploads}")
    private String UPLOAD_DIR;

    // 🔒 ALLOWED FILE TYPES (SECURITY: Prevent malicious file uploads)
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png"
    );

    // 🔒 MAX FILE SIZE (10MB)
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    public String saveFile(MultipartFile file) throws Exception {

        // 🔒 SECURITY CHECK 1: Validate file is not empty
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        // 🔒 SECURITY CHECK 2: Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }

        // 🔒 SECURITY CHECK 3: Validate file type (MIME type)
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Only PDF, JPG, JPEG, and PNG files are allowed");
        }

        // create folder if missing
        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            boolean created = uploadFolder.mkdirs();
            System.out.println("UPLOAD FOLDER CREATED: " + created);
        }

        // Sanitize filename: remove path traversal attempts
        String originalFileName = file.getOriginalFilename();
        if (originalFileName != null && originalFileName.contains("..")) {
            throw new IllegalArgumentException("Invalid filename");
        }

        String fileName = UUID.randomUUID() + "_" + originalFileName;

        File destination = new File(UPLOAD_DIR + fileName);

        // this is the REAL file write
        file.transferTo(destination);

        System.out.println("FILE SAVED TO: " + destination.getAbsolutePath());

        return fileName;
    }

    public void deleteFile(String fileName) {
        if (fileName == null) return;
        
        File file = new File(UPLOAD_DIR + fileName);
        if (file.exists()) {
            boolean deleted = file.delete();
            System.out.println("FILE DELETED (" + deleted + "): " + fileName);
        }
    }
}
