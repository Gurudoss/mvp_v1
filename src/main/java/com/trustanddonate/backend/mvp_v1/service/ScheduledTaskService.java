package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.RequestStatus;
import com.trustanddonate.backend.mvp_v1.model.StudentRequest;
import com.trustanddonate.backend.mvp_v1.repository.StudentRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);
    private final StudentRequestRepository requestRepo;
    private final RequestTrackingService trackingService;

    public ScheduledTaskService(StudentRequestRepository requestRepo, RequestTrackingService trackingService) {
        this.requestRepo = requestRepo;
        this.trackingService = trackingService;
    }

    /**
     * Runs every day at 1:00 AM.
     * Finds all VERIFIED requests where the deadline has passed and moves them to EXPIRED.
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void expirePendingRequests() {
        log.info("Running scheduled task to expire requests...");
        List<StudentRequest> requestsToExpire = requestRepo.findAllByStatusAndDeadlineBefore(RequestStatus.VERIFIED, LocalDate.now());

        if (requestsToExpire.isEmpty()) {
            log.info("No requests to expire.");
            return;
        }

        log.info("Found {} requests to expire.", requestsToExpire.size());
        for (StudentRequest req : requestsToExpire) {
            req.setStatus(RequestStatus.EXPIRED);
            trackingService.track(req, RequestStatus.EXPIRED, "SYSTEM", "Funding window closed. The deadline for this request has passed.");
        }
        requestRepo.saveAll(requestsToExpire);
        log.info("Successfully expired {} requests.", requestsToExpire.size());
    }
}