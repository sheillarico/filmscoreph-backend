package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.AuditLog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AdminAuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    // =========================================================
    // DELETE LOGS OLDER THAN CUTOFF
    // =========================================================

    @Modifying
    @Query("""
        DELETE FROM AuditLog a
        WHERE a.createdAt < :cutoff
    """)
    int deleteOlderThan(
            @Param("cutoff")
            LocalDateTime cutoff
    );

    // =========================================================
    // DELETE ALL LOGS
    // =========================================================

    @Modifying
    @Query("""
        DELETE FROM AuditLog
    """)
    int deleteAllLogs();
}