package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RequestDocumentRepository
        extends JpaRepository<RequestDocument, Long> {

    List<RequestDocument> findByRequestId(Long requestId);
    Optional<RequestDocument> findByFilePath(String filePath);
}
