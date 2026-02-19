package com.trustanddonate.backend.mvp_v1.dto.response;

public class RequestDocumentResponse {

    private Long id;
    private String fileName;
    private String fileUrl;

    public RequestDocumentResponse(Long id, String fileName, String fileUrl) {
        this.id = id;
        this.fileName = fileName;
        this.fileUrl = fileUrl;
    }

    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public String getFileUrl() { return fileUrl; }
}
