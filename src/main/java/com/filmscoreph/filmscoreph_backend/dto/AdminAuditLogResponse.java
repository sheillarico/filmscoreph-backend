package com.filmscoreph.filmscoreph_backend.dto;

import java.time.LocalDateTime;

public class AdminAuditLogResponse {

    private Long id;

    private Long adminId;
    private String adminName;
    private String adminEmail;
    private String adminAvatarUrl;

    private String action;
    private String targetType;
    private Long targetId;
    private String description;
    private LocalDateTime createdAt;

    public AdminAuditLogResponse(
            Long id,
            Long adminId,
            String adminName,
            String adminEmail,
            String adminAvatarUrl,
            String action,
            String targetType,
            Long targetId,
            String description,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.adminId = adminId;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminAvatarUrl = adminAvatarUrl;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getAdminId() {
        return adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    public String getAdminAvatarUrl() {
        return adminAvatarUrl;
    }

    public String getAction() {
        return action;
    }

    public String getTargetType() {
        return targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}