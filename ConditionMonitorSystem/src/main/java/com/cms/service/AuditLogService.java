package com.cms.service;

import com.cms.dto.AuditLogResponse;
import com.cms.model.User;
import com.cms.repository.AuditLogRepository;
import com.cms.security.CurrentUserService;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final CurrentUserService currentUserService;

    public AuditLogService(AuditLogRepository auditLogRepository, CurrentUserService currentUserService) {
        this.auditLogRepository = auditLogRepository;
        this.currentUserService = currentUserService;
    }

    public Page<AuditLogResponse> getLogs(
            String action,
            String username,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    ) {
        Specification<com.cms.model.AuditLog> spec = Specification.where(null);
        User current = currentUserService.currentUser();

        if (!currentUserService.isSuperAdmin(current)) {
            Long companyId = currentUserService.requiredCompanyId(current);
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("company").get("id"), companyId));
        }

        if (action != null && !action.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(cb.lower(root.get("action")), action.toLowerCase()));
        }
        if (username != null && !username.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("username")), "%" + username.toLowerCase() + "%"));
        }
        if (from != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("timestamp"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("timestamp"), to));
        }

        return auditLogRepository.findAll(spec, pageable)
                .map(log -> new AuditLogResponse(
                        log.getId(),
                        log.getAction(),
                        log.getUsername(),
                        log.getDetails(),
                        log.getTimestamp()
                ));
    }
}

