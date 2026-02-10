package com.trustanddonate.backend.mvp_v1.repository;

import com.trustanddonate.backend.mvp_v1.model.RequestTracking;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestTrackingRepository
        extends JpaRepository<RequestTracking, Long> {

    List<RequestTracking> findByRequestOrderByCreatedAtAsc(StudentRequest request);
}
