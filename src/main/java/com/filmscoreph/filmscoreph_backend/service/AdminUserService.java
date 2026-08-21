package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.dto.AdminUserResponse;
import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.ReviewRepository;
import com.filmscoreph.filmscoreph_backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminUserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private AuditLogService auditLogService;

    // =========================================================
    // GET ALL USERS
    // =========================================================

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // GET SINGLE USER
    // =========================================================

    @Transactional(readOnly = true)
    public AdminUserResponse getUser(Long id) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        return toResponse(user);
    }

    // =========================================================
    // UPDATE ROLE / BLOCK
    // =========================================================
    //
    // This MUST match AdminUserController:
    //
    // updateUser(
    //     id,
    //     role,
    //     blocked,
    //     admin
    // )
    //
    // =========================================================

    @Transactional
    public User updateUser(
            Long id,
            User.Role role,
            Boolean blocked,
            User admin
    ) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        User.Role oldRole =
                user.getRole();

        Boolean oldBlocked =
                user.getBlocked();

        // =====================================================
        // ROLE CHANGE
        // =====================================================

        if (
                role != null &&
                        role != oldRole
        ) {

            // Do not remove the final administrator
            if (
                    oldRole == User.Role.ADMIN &&
                            role != User.Role.ADMIN
            ) {

                long adminCount =
                        userRepository
                                .countByRole(
                                        User.Role.ADMIN
                                );

                if (adminCount <= 1) {
                    throw new RuntimeException(
                            "At least one administrator must remain."
                    );
                }
            }

            user.setRole(role);

            if (role == User.Role.ADMIN) {

                auditLogService.log(
                        "PROMOTE_USER",
                        "USER",
                        user.getId(),
                        "Promoted user \"" +
                                user.getName() +
                                "\" to admin"
                );

            } else {

                auditLogService.log(
                        "DEMOTE_USER",
                        "USER",
                        user.getId(),
                        "Demoted user \"" +
                                user.getName() +
                                "\" to user"
                );
            }
        }

        // =====================================================
        // BLOCK / UNBLOCK
        // =====================================================

        if (
                blocked != null &&
                        !blocked.equals(oldBlocked)
        ) {

            /*
             * An administrator cannot block themselves.
             */
            if (
                    admin != null &&
                            admin.getId().equals(
                                    user.getId()
                            ) &&
                            Boolean.TRUE.equals(blocked)
            ) {
                throw new RuntimeException(
                        "You cannot block your own administrator account."
                );
            }

            user.setBlocked(blocked);

            if (
                    Boolean.TRUE.equals(blocked)
            ) {

                auditLogService.log(
                        "BLOCK_USER",
                        "USER",
                        user.getId(),
                        "Blocked user \"" +
                                user.getName() +
                                "\""
                );

            } else {

                auditLogService.log(
                        "UNBLOCK_USER",
                        "USER",
                        user.getId(),
                        "Unblocked user \"" +
                                user.getName() +
                                "\""
                );
            }
        }

        return userRepository.save(user);
    }

    // =========================================================
    // DELETE USER
    // =========================================================

    @Transactional
    public void deleteUser(
            Long id,
            User admin
    ) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        /*
         * Do not allow deletion of the final administrator.
         */
        if (
                user.getRole() == User.Role.ADMIN
        ) {

            long adminCount =
                    userRepository.countByRole(
                            User.Role.ADMIN
                    );

            if (adminCount <= 1) {
                throw new RuntimeException(
                        "At least one administrator must remain."
                );
            }
        }

        String userName =
                user.getName();

        userRepository.delete(user);

        auditLogService.log(
                "DELETE_USER",
                "USER",
                id,
                "Deleted user \"" +
                        userName +
                        "\""
        );
    }

    // =========================================================
    // DTO MAPPING
    // =========================================================

    private AdminUserResponse toResponse(
            User user
    ) {

        long reviewCount =
                reviewRepository.countByUserId(
                        user.getId()
                );

        return new AdminUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAvatarUrl(),
                user.getProvider(),
                user.getRole(),
                user.getCreatedAt(),
                user.getLastLoginAt(),
                reviewCount,
                user.getBlocked()
        );
    }
}