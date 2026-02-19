package com.trustanddonate.backend.mvp_v1.service;

import com.trustanddonate.backend.mvp_v1.model.AdminAuditLog;
import com.trustanddonate.backend.mvp_v1.repository.AdminAuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AdminAuditLogRepository repo;

    public AuditLogService(AdminAuditLogRepository repo) {
        this.repo = repo;
    }

    public void log(String actorEmail, String action, String target) {

        AdminAuditLog log = new AdminAuditLog();
        log.setActorEmail(actorEmail);
        log.setAction(action);
        log.setTarget(target);

        repo.save(log);
    }

    public List<AdminAuditLog> getAllLogs() {
        return repo.findAll();
    }
}
