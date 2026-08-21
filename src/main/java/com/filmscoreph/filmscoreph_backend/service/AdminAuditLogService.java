package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.AuditLog;
import com.filmscoreph.filmscoreph_backend.repository.AdminAuditLogRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AdminAuditLogService {

    @Autowired
    private AdminAuditLogRepository auditLogRepository;

    // =========================================================
    // GET AUDIT LOGS
    // =========================================================

    public Page<AuditLog> getAuditLogs(
            int page,
            int size
    ) {

        int safePage =
                Math.max(
                        page,
                        0
                );

        int safeSize =
                Math.min(
                        Math.max(
                                size,
                                1
                        ),
                        100
                );

        Pageable pageable =
                PageRequest.of(
                        safePage,
                        safeSize,
                        Sort.by(
                                Sort.Direction.DESC,
                                "createdAt"
                        )
                );

        return auditLogRepository.findAll(
                pageable
        );
    }

    // =========================================================
    // CLEAR LOGS OLDER THAN X DAYS
    // =========================================================

    @Transactional
    public int clearOlderThan(
            int days
    ) {

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Days must be greater than zero."
            );
        }

        LocalDateTime cutoff =
                LocalDateTime.now()
                        .minusDays(days);

        return auditLogRepository.deleteOlderThan(
                cutoff
        );
    }

    // =========================================================
    // CLEAR ALL AUDIT LOGS
    // =========================================================

    @Transactional
    public int clearAll() {

        return auditLogRepository.deleteAllLogs();
    }
}