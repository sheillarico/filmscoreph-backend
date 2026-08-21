package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // =========================================================
    // GOOGLE OAUTH2 - FIND OR CREATE USER
    // =========================================================

    public User findOrCreateUser(
            String email,
            String name,
            String avatarUrl,
            String provider,
            String providerId
    ) {

        /*
         * First, search by email.
         *
         * This prevents duplicate users when a user already
         * exists in the database but has not yet been linked
         * to their Google account.
         */
        return userRepository.findByEmail(email)
                .map(existingUser -> {

                    // Update the user's Google information
                    existingUser.setName(name);
                    existingUser.setAvatarUrl(avatarUrl);
                    existingUser.setProvider(provider);
                    existingUser.setProviderId(providerId);

                    /*
                     * IMPORTANT:
                     * Do not change the existing user's role.
                     *
                     * This preserves ADMIN users as ADMIN.
                     */
                    return userRepository.save(existingUser);
                })

                /*
                 * If no account exists with this email,
                 * create a new USER account.
                 */
                .orElseGet(() -> {

                    User newUser = new User();

                    newUser.setEmail(email);
                    newUser.setName(name);
                    newUser.setAvatarUrl(avatarUrl);
                    newUser.setProvider(provider);
                    newUser.setProviderId(providerId);

                    // Default role for new Google accounts
                    newUser.setRole(User.Role.USER);

                    // New accounts are not blocked
                    newUser.setBlocked(false);

                    return userRepository.save(newUser);
                });
    }

    // =========================================================
    // FIND USER BY EMAIL
    // =========================================================

    public User findByEmail(
            String email
    ) {

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Current user not found"
                        )
                );
    }

    // =========================================================
    // SAVE USER
    // =========================================================

    public void saveUser(
            User user
    ) {

        userRepository.save(user);
    }
}

