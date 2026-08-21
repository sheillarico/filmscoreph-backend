package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.dto.AdminUserResponse;
import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.service.AdminUserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    // =========================================================
    // GET ALL USERS
    // =========================================================

    @GetMapping
    public List<AdminUserResponse> getUsers() {
        return adminUserService.getAllUsers();
    }

    // =========================================================
    // GET SINGLE USER
    // =========================================================

    @GetMapping("/{id}")
    public AdminUserResponse getUser(
            @PathVariable Long id
    ) {
        return adminUserService.getUser(id);
    }

    // =========================================================
    // UPDATE ROLE / BLOCK
    // =========================================================

    @PutMapping("/{id}")
    public AdminUserResponse updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateRequest request,
            Authentication authentication
    ) {

        User admin =
                (User) authentication.getPrincipal();

        /*
         * An administrator cannot block their own account.
         *
         * Demoting yourself is allowed.
         * Deleting yourself is allowed.
         */
        if (
                admin.getId().equals(id) &&
                        Boolean.TRUE.equals(
                                request.getBlocked()
                        )
        ) {
            throw new RuntimeException(
                    "You cannot block your own administrator account."
            );
        }

        User updatedUser =
                adminUserService.updateUser(
                        id,
                        request.getRole(),
                        request.getBlocked(),
                        admin
                );

        return adminUserService.getUser(
                updatedUser.getId()
        );
    }

    // =========================================================
    // DELETE USER
    // =========================================================

    @DeleteMapping("/{id}")
    public void deleteUser(
            @PathVariable Long id,
            Authentication authentication
    ) {

        User admin =
                (User) authentication.getPrincipal();

        /*
         * Self-deletion is allowed according to the
         * current admin-management rules.
         *
         * AdminUserService should still enforce that
         * at least one administrator remains.
         */
        adminUserService.deleteUser(
                id,
                admin
        );
    }

    // =========================================================
    // REQUEST DTO
    // =========================================================

    public static class UserUpdateRequest {

        private User.Role role;

        private Boolean blocked;

        public User.Role getRole() {
            return role;
        }

        public void setRole(
                User.Role role
        ) {
            this.role = role;
        }

        public Boolean getBlocked() {
            return blocked;
        }

        public void setBlocked(
                Boolean blocked
        ) {
            this.blocked = blocked;
        }
    }
}