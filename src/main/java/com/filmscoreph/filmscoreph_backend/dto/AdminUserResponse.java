package com.filmscoreph.filmscoreph_backend.dto;

import com.filmscoreph.filmscoreph_backend.model.User;

import java.time.LocalDateTime;

public class AdminUserResponse {

    private Long id;
    private String name;
    private String email;
    private String avatarUrl;
    private String provider;
    private User.Role role;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    private Long reviewCount;
    private Boolean blocked;

    public AdminUserResponse(
            Long id,
            String name,
            String email,
            String avatarUrl,
            String provider,
            User.Role role,
            LocalDateTime createdAt,
            LocalDateTime lastLoginAt,
            Long reviewCount,
            Boolean blocked
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.provider = provider;
        this.role = role;
        this.createdAt = createdAt;
        this.lastLoginAt = lastLoginAt;
        this.reviewCount = reviewCount;
        this.blocked = blocked;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getProvider() {
        return provider;
    }

    public User.Role getRole() {
        return role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public Long getReviewCount() {
        return reviewCount;
    }

    public Boolean getBlocked() {
        return blocked;
    }
}