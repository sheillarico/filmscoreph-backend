package com.filmscoreph.filmscoreph_backend.security;

import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthFilter
        extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestPath =
                request.getRequestURI();

        String authHeader =
                request.getHeader("Authorization");

        if (
                authHeader != null &&
                        authHeader.startsWith("Bearer ")
        ) {

            String token =
                    authHeader.substring(7);

            try {
                String email =
                        jwtUtil.extractEmail(token);

                Optional<User> userOpt =
                        userRepository.findByEmail(
                                email
                        );

                if (userOpt.isPresent()) {

                    User user =
                            userOpt.get();

                    // =====================================================
                    // BLOCKED USER
                    // =====================================================

                    if (
                            Boolean.TRUE.equals(
                                    user.getBlocked()
                            )
                    ) {

                        /*
                         * A blocked user is allowed to reach the
                         * blocked-account page, but normal authenticated
                         * API access is denied.
                         *
                         * The blocked-account appeal endpoint itself
                         * uses the HTTP session instead of this JWT.
                         */

                        if (
                                requestPath.equals(
                                        "/api/reports/blocked-account"
                                )
                        ) {
                            filterChain.doFilter(
                                    request,
                                    response
                            );
                            return;
                        }

                        response.setStatus(
                                HttpServletResponse.SC_FORBIDDEN
                        );

                        response.setContentType(
                                "application/json"
                        );

                        response.getWriter().write(
                                """
                                {
                                    "error": "ACCOUNT_BLOCKED",
                                    "message": "Your account has been blocked."
                                }
                                """
                        );

                        return;
                    }

                    // =====================================================
                    // NORMAL USER
                    // =====================================================

                    if (
                            SecurityContextHolder
                                    .getContext()
                                    .getAuthentication()
                                    == null
                    ) {

                        String role =
                                user.getRole().name();

                        UsernamePasswordAuthenticationToken
                                authToken =
                                new UsernamePasswordAuthenticationToken(
                                        user,
                                        null,
                                        List.of(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_" + role
                                                )
                                        )
                                );

                        SecurityContextHolder
                                .getContext()
                                .setAuthentication(
                                        authToken
                                );
                    }
                }

            } catch (Exception e) {
                // Invalid or expired JWT.
                // Leave the SecurityContext unauthenticated.
            }
        }

        filterChain.doFilter(
                request,
                response
        );
    }
}