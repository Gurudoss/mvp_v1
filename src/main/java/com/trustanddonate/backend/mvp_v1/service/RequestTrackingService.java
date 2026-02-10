package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.*;
import com.trustanddonate.backend.mvp_v1.repository.RequestTrackingRepository;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import com.trustanddonate.backend.mvp_v1.dto.response.RequestTrackingResponse;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RequestTrackingService {

    private final RequestTrackingRepository repo;
    private final StudentRequestRepository requestRepo;

    public RequestTrackingService(
            RequestTrackingRepository repo,
            StudentRequestRepository requestRepo
    ) {
        this.repo = repo;
        this.requestRepo = requestRepo;
    }

    // 🔹 Track an event
    public void track(
            StudentRequest request,
            RequestStatus status,
            String actor,
            String message
    ) {
        RequestTracking t = new RequestTracking();
        t.setRequest(request);
        t.setStatus(status);
        t.setActorRole(actor);
        t.setMessage(message);
        repo.save(t);
    }

    // 🔹 Get tracking by request (used internally)
    public List<RequestTrackingResponse> getTracking(StudentRequest request) {
        return repo.findByRequestOrderByCreatedAtAsc(request)
                .stream()
                .map(t -> {
                    RequestTrackingResponse r = new RequestTrackingResponse();
                    r.status = t.getStatus().name();
                    r.actorRole = t.getActorRole();
                    r.message = t.getMessage();
                    r.createdAt = t.getCreatedAt();
                    return r;
                })
                .toList();
    }

    // 🔹 Get timeline by request ID (API use)
    public List<RequestTrackingResponse> getTimeline(Long requestId) {
        StudentRequest req = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        return getTracking(req);
    }
}
