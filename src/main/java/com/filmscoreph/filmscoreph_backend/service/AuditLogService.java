package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.AuditLog;
import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.AdminAuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    @Autowired
    private AdminAuditLogRepository auditLogRepository;

    // =========================================================
    // LOG USING CURRENTLY AUTHENTICATED ADMIN
    // =========================================================

    @Transactional
    public AuditLog log(
            String action,
            String targetType,
            Long targetId,
            String description
    ) {

        User admin = getCurrentAdmin();

        return record(
                admin,
                action,
                targetType,
                targetId,
                description
        );
    }

    // =========================================================
    // RECORD USING EXPLICIT ADMIN
    // =========================================================

    @Transactional
    public AuditLog record(
            User admin,
            String action,
            String targetType,
            Long targetId,
            String description
    ) {

        if (admin == null) {
            throw new RuntimeException(
                    "Administrator is required for audit logging."
            );
        }

        AuditLog auditLog =
                new AuditLog();

        auditLog.setAdmin(admin);
        auditLog.setAction(action);
        auditLog.setTargetType(targetType);
        auditLog.setTargetId(targetId);
        auditLog.setDescription(description);

        return auditLogRepository.save(
                auditLog
        );
    }

    // =========================================================
    // CURRENT ADMIN
    // =========================================================

    private User getCurrentAdmin() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (
                authentication == null ||
                        !authentication.isAuthenticated()
        ) {
            throw new RuntimeException(
                    "Current administrator is not authenticated."
            );
        }

        Object principal =
                authentication.getPrincipal();

        if (!(principal instanceof User)) {
            throw new RuntimeException(
                    "Current administrator could not be identified."
            );
        }

        User user =
                (User) principal;

        if (
                user.getRole() != User.Role.ADMIN
        ) {
            throw new RuntimeException(
                    "Current user is not an administrator."
            );
        }

        return user;
    }
}