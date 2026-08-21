package com.filmscoreph.filmscoreph_backend.dto;

import java.time.LocalDateTime;

public class AuditLogResponse {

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

    public AuditLogResponse() {
    }

    public AuditLogResponse(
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

    public void setId(Long id) {
        this.id = id;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    public void setAdminAvatarUrl(String adminAvatarUrl) {
        this.adminAvatarUrl = adminAvatarUrl;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}