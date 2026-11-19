package com.filmscoreph.filmscoreph_backend.config;

import com.filmscoreph.filmscoreph_backend.security.JwtAuthFilter;
import com.filmscoreph.filmscoreph_backend.security.OAuth2  LoginSuccessHandler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Autowired
    private OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    // =========================================================
    // AUDIT LOG SECURITY (ADMIN ONLY, ALL METHODS)
    // =========================================================

    @Bean
    @Order(1)
    public SecurityFilterChain auditLogSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .securityMatcher("/api/audit-logs/**")

                .cors(cors ->
                        cors.configurationSource(
                                corsConfigurationSource()
                        )
                )

                .csrf(csrf ->
                        csrf.disable()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers(
                                        HttpMethod.OPTIONS,
                                        "/api/audit-logs/**"
                                ).permitAll()

                                // GET, DELETE, everything else: ADMIN only
                                .anyRequest().hasRole("ADMIN")
                )

                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // =========================================================
    // MAIN API SECURITY
    // =========================================================

    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .securityMatcher("/api/**")

                .cors(cors ->
                        cors.configurationSource(
                                corsConfigurationSource()
                        )
                )

                .csrf(csrf ->
                        csrf.disable()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .authorizeHttpRequests(auth ->
                        auth

                                // =================================================
                                // CORS / PREFLIGHT
                                // =================================================

                                .requestMatchers(
                                        HttpMethod.OPTIONS,
                                        "/**"
                                ).permitAll()

                                // =================================================
                                // CHAT SUPPORT
                                // =================================================

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/chat"
                                ).permitAll()

                                // =================================================
                                // MOVIES
                                // =================================================

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/movies/**"
                                ).permitAll()

                                // Public view counter (must be ABOVE the admin POST rule)
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/movies/*/view"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/movies/**"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/movies/**"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/movies/**"
                                ).hasRole("ADMIN")

                                // =================================================
                                // GENRES
                                // =================================================

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/genres/**"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/genres/**"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/genres/**"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/genres/**"
                                ).hasRole("ADMIN")

                                // =================================================
                                // REVIEWS
                                // =================================================

                                // Full review list is ADMIN only (must be ABOVE the public rule)
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/reviews"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/reviews/**"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/reviews"
                                ).authenticated()

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/reviews/**"
                                ).hasRole("ADMIN")

                                // =================================================
                                // USERS
                                // =================================================

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/users/**"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/users/**"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/users/**"
                                ).hasRole("ADMIN")

                                // =================================================
                                // REPORTS
                                // =================================================

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/reports/blocked-account"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/reports"
                                ).authenticated()

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/reports"
                                ).hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/reports/**"
                                ).hasRole("ADMIN")

                                // =================================================
                                // ADMIN
                                // =================================================

                                .requestMatchers(
                                        "/api/admin/**"
                                ).hasRole("ADMIN")

                                .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // =========================================================
    // WEB / GOOGLE OAUTH
    // =========================================================

    @Bean
    @Order(3)
    public SecurityFilterChain webSecurityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(cors ->
                        cors.configurationSource(
                                corsConfigurationSource()
                        )
                )

                .csrf(csrf ->
                        csrf.disable()
                )

                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers(
                                        "/oauth2/**",
                                        "/login/**"
                                ).permitAll()

                                .anyRequest().permitAll()
                )

                .oauth2Login(oauth2 ->
                        oauth2.successHandler(
                                oAuth2LoginSuccessHandler
                        )
                );

        return http.build();
    }

    // =========================================================
    // CORS
    // =========================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config =
                new CorsConfiguration();

        config.setAllowedOriginPatterns(
                List.of(
                        "http://localhost:5173",
                        "http://127.0.0.1:5173",
                        "https://*.vercel.app"
                )
        );

        config.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
        );

        config.setAllowedHeaders(
                List.of("*")
        );

        config.setExposedHeaders(
                List.of("Authorization")
        );

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                config
        );

        return source;
    }
}