package com.filmscoreph.filmscoreph_backend.security;

import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler
        implements AuthenticationSuccessHandler {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauthUser =
                (OAuth2User) authentication.getPrincipal();

        String email =
                oauthUser.getAttribute("email");

        String name =
                oauthUser.getAttribute("name");

        String avatarUrl =
                oauthUser.getAttribute("picture");

        String providerId =
                oauthUser.getAttribute("sub");

        User user =
                userService.findOrCreateUser(
                        email,
                        name,
                        avatarUrl,
                        "GOOGLE",
                        providerId
                );

        // =========================================================
        // BLOCKED ACCOUNT
        // =========================================================

        if (Boolean.TRUE.equals(user.getBlocked())) {

            request.getSession().setAttribute(
                    BlockedAccountSession.BLOCKED_USER_ID,
                    user.getId()
            );

            response.sendRedirect(
                    frontendUrl + "/blocked-account"
            );

            return;
        }

        // =========================================================
        // NORMAL LOGIN
        // =========================================================

        String token =
                jwtUtil.generateToken(
                        user.getEmail(),
                        user.getRole().name()
                );

        response.sendRedirect(
                frontendUrl
                        + "/oauth-success?token="
                        + token
        );
    }
}