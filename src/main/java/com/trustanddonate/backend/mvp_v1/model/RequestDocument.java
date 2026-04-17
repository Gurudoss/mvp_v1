package com.trustanddonate.backend.mvp_v1.model;

import jakarta.persistence.*;

@Entity
@Table(name = "request_documents")
public class RequestDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "request_id", nullable = false)
    private StudentRequest request;

    private String fileName;
    private String fileType;
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestDocumentType docType = RequestDocumentType.APPLICATION_DOC;

    // getters & setters
    public Long getId() { return id; }

    public StudentRequest getRequest() { return request; }
    public void setRequest(StudentRequest request) { this.request = request; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public RequestDocumentType getDocType() { return docType; }
    public void setDocType(RequestDocumentType docType) { this.docType = docType; }
}
