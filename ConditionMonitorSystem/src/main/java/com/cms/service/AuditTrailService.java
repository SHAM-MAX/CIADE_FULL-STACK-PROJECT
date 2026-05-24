package com.cms.service;

import com.cms.model.AuditLog;
import com.cms.repository.AuditLogRepository;
import com.cms.repository.UserRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class AuditTrailService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditTrailService(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    public void record(String action, String username, String details) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setUsername(username);
        if (username != null && !username.isBlank()) {
            userRepository.findByEmail(username.trim().toLowerCase())
                    .map(com.cms.model.User::getCompany)
                    .ifPresent(log::setCompany);
        }
        log.setDetails(details == null ? null : details.substring(0, Math.min(details.length(), 255)));
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }
}
