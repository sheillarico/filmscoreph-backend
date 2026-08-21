package com.filmscoreph.filmscoreph_backend.service;

import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User findOrCreateUser(
            String email,
            String name,
            String avatarUrl,
            String provider,
            String providerId
    ) {
        return userRepository
                .findByProviderAndProviderId(
                        provider,
                        providerId
                )
                .map(existingUser -> {

                    existingUser.setEmail(email);
                    existingUser.setName(name);
                    existingUser.setAvatarUrl(
                            avatarUrl
                    );

                    return userRepository.save(
                            existingUser
                    );
                })
                .orElseGet(() -> {

                    User newUser =
                            new User();

                    newUser.setEmail(email);
                    newUser.setName(name);
                    newUser.setAvatarUrl(
                            avatarUrl
                    );
                    newUser.setProvider(
                            provider
                    );
                    newUser.setProviderId(
                            providerId
                    );
                    newUser.setRole(
                            User.Role.USER
                    );
                    newUser.setBlocked(
                            false
                    );

                    return userRepository.save(
                            newUser
                    );
                });
    }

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

    public void saveUser(User user) {
        userRepository.save(user);
    }
}