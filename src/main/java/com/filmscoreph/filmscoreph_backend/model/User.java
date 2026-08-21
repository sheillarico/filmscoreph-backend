package com.filmscoreph.filmscoreph_backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    private String avatarUrl;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String providerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    private String themePreference = "light";

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt =
            LocalDateTime.now();

    private LocalDateTime lastLoginAt;

    @Column(nullable = false)
    private Boolean blocked = false;

    public enum Role {
        USER,
        ADMIN
    }
}