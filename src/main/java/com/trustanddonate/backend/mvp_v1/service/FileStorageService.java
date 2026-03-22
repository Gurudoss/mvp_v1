package com.trustanddonate.backend.mvp_v1.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    // Use a path relative to the user's home directory for better portability.
    @Value("${file.upload.dir:${user.home}/trust-and-donate-uploads}")
    private String UPLOAD_DIR;

    // 🔒 ALLOWED FILE TYPES (SECURITY: Prevent malicious file uploads)
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png",
            "video/mp4",
            "video/webm"
    );

    // 🔒 MAX FILE SIZE (10MB)
    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // Increased to 50MB for Video

    public String saveFile(MultipartFile file) throws Exception {

        // 🔒 SECURITY CHECK 1: Validate file is not empty
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        // 🔒 SECURITY CHECK 2: Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }

        // 🔒 SECURITY CHECK 3: Validate file type (MIME type + Magic Numbers)
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type. Only PDF, JPG, PNG, and MP4/WebM videos are allowed");
        }

        validateMagicNumber(file);

        // create folder if missing
        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            boolean created = uploadFolder.mkdirs();
            log.info("UPLOAD FOLDER CREATED: {}", created);
        }

        // Sanitize filename: remove path traversal attempts
        String originalFileName = file.getOriginalFilename();
        if (originalFileName != null && originalFileName.contains("..")) {
            throw new IllegalArgumentException("Invalid filename");
        }

        String fileName = UUID.randomUUID() + "_" + originalFileName;

        File destination = new File(uploadFolder, fileName);

        // this is the REAL file write
        file.transferTo(destination);

        log.info("FILE SAVED TO: {}", destination.getAbsolutePath());

        return fileName;
    }

    public void deleteFile(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return;
        }

        // 🔒 SECURITY: Prevent path traversal attacks
        if (fileName.contains("..")) {
            log.warn("Attempted path traversal in deleteFile: {}", fileName);
            return;
        }

        File uploadFolder = new File(UPLOAD_DIR);
        File fileToDelete = new File(uploadFolder, fileName);

        // 🔒 SECURITY: Double-check that the resolved path is inside the upload directory
        try {
            if (!fileToDelete.getCanonicalPath().startsWith(uploadFolder.getCanonicalPath())) {
                log.error("Security violation: Attempt to delete file outside of upload directory: {}", fileToDelete.getCanonicalPath());
                return;
            }
        } catch (java.io.IOException e) {
            log.error("Error checking canonical path for file deletion: {}", e.getMessage());
            return;
        }

        if (fileToDelete.exists() && !fileToDelete.delete()) {
            log.error("Failed to delete file: {}", fileToDelete.getAbsolutePath());
        }
    }

    // 🔒 SECURITY: Verify file content signatures (Magic Numbers)
    private void validateMagicNumber(MultipartFile file) throws Exception {
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[8]; // Read first 8 bytes
            int bytesRead = is.read(header);
            if (bytesRead < 4) {
                throw new IllegalArgumentException("Invalid file content.");
            }

            // Hex signatures
            // JPEG: FF D8 FF
            // PNG: 89 50 4E 47 0D 0A 1A 0A
            // PDF: 25 50 44 46 (%PDF)

            if (isJpeg(header)) return;
            if (isPng(header)) return;
            if (isPdf(header)) return;
            if (isMp4(header)) return;
            if (isWebM(header)) return;

            throw new IllegalArgumentException("File content does not match the allowed extension (Spoofing attempt detected).");
        }
    }

    private boolean isJpeg(byte[] header) {
        return header[0] == (byte) 0xFF && header[1] == (byte) 0xD8 && header[2] == (byte) 0xFF;
    }

    private boolean isPng(byte[] header) {
        return header[0] == (byte) 0x89 && header[1] == (byte) 0x50 &&
               header[2] == (byte) 0x4E && header[3] == (byte) 0x47;
    }

    private boolean isPdf(byte[] header) {
        return header[0] == (byte) 0x25 && header[1] == (byte) 0x50 &&
               header[2] == (byte) 0x44 && header[3] == (byte) 0x46;
    }

    private boolean isMp4(byte[] header) {
        // MP4 signature 'ftyp' usually appears at offset 4
        return header[4] == (byte) 0x66 && header[5] == (byte) 0x74 &&
               header[6] == (byte) 0x79 && header[7] == (byte) 0x70;
    }

    private boolean isWebM(byte[] header) {
        // EBML ID for WebM is 1A 45 DF A3
        return header[0] == (byte) 0x1A && header[1] == (byte) 0x45 &&
               header[2] == (byte) 0xDF && header[3] == (byte) 0xA3;
    }

    public Resource loadFileAsResource(String fileName) {
        try {
            if (fileName.contains("..")) throw new RuntimeException("Invalid path");

            Path filePath = Paths.get(UPLOAD_DIR).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found " + fileName, ex);
        }
    }
}
