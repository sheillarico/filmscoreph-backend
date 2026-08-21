package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.dto.AuditLogResponse;
import com.filmscoreph.filmscoreph_backend.model.AuditLog;
import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.service.AdminAuditLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/audit-logs")
public class AdminAuditLogController {

    @Autowired
    private AdminAuditLogService auditLogService;

    // =========================================================
    // GET PAGINATED AUDIT LOGS
    // =========================================================

    @GetMapping
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {

        Page<AuditLog> logs =
                auditLogService.getAuditLogs(
                        page,
                        size
                );

        Page<AuditLogResponse> response =
                logs.map(this::toResponse);

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // CLEAR LOGS OLDER THAN X DAYS
    // =========================================================
    //
    // DELETE /api/audit-logs/clear?days=7
    //
    // =========================================================

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearOlderThan(
            @RequestParam int days
    ) {

        int deleted =
                auditLogService.clearOlderThan(days);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Audit logs cleared successfully.",

                        "deleted",
                        deleted,

                        "deletedCount",
                        deleted
                )
        );
    }

    // =========================================================
    // CLEAR ALL AUDIT LOGS
    // =========================================================
    //
    // DELETE /api/audit-logs/clear-all
    //
    // =========================================================

    @DeleteMapping("/clear-all")
    public ResponseEntity<Map<String, Object>> clearAll() {

        int deleted =
                auditLogService.clearAll();

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "All audit logs cleared successfully.",

                        "deleted",
                        deleted,

                        "deletedCount",
                        deleted
                )
        );
    }

    // =========================================================
    // LEGACY ENDPOINT
    // =========================================================
    //
    // DELETE /api/audit-logs/older-than?days=7
    //
    // Kept so older frontend code will still work.
    //
    // =========================================================

    @DeleteMapping("/older-than")
    public ResponseEntity<Map<String, Object>> clearOlderThanLegacy(
            @RequestParam int days
    ) {

        int deleted =
                auditLogService.clearOlderThan(days);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Audit logs cleared successfully.",

                        "deleted",
                        deleted,

                        "deletedCount",
                        deleted
                )
        );
    }

    // =========================================================
    // ENTITY -> DTO
    // =========================================================

    private AuditLogResponse toResponse(
            AuditLog log
    ) {

        User admin =
                log.getAdmin();

        return new AuditLogResponse(

                log.getId(),

                admin != null
                        ? admin.getId()
                        : null,

                admin != null
                        ? admin.getName()
                        : "Unknown admin",

                admin != null
                        ? admin.getEmail()
                        : null,

                admin != null
                        ? admin.getAvatarUrl()
                        : null,

                log.getAction(),

                log.getTargetType(),

                log.getTargetId(),

                log.getDescription(),

                log.getCreatedAt()
        );
    }
}