package com.filmscoreph.filmscoreph_backend.controller;

import com.filmscoreph.filmscoreph_backend.model.ProblemReport;
import com.filmscoreph.filmscoreph_backend.model.User;
import com.filmscoreph.filmscoreph_backend.repository.ProblemReportRepository;
import com.filmscoreph.filmscoreph_backend.repository.UserRepository;
import com.filmscoreph.filmscoreph_backend.security.BlockedAccountSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ProblemReportController {

    @Autowired
    private ProblemReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    // =========================================================
    // NORMAL USER REPORT
    // =========================================================

    @PostMapping
    public ProblemReport submitReport(
            @RequestBody ReportRequest request,
            Authentication authentication
    ) {

        if (
                authentication == null ||
                        !(authentication.getPrincipal() instanceof User)
        ) {
            throw new RuntimeException(
                    "User authentication is required."
            );
        }

        User currentUser =
                (User) authentication.getPrincipal();

        if (
                request.getMessage() == null ||
                        request.getMessage().trim().isEmpty()
        ) {
            throw new RuntimeException(
                    "Please enter a message."
            );
        }

        ProblemReport report =
                new ProblemReport();

        report.setUser(currentUser);
        report.setMessage(
                request.getMessage().trim()
        );

        return reportRepository.save(report);
    }

    // =========================================================
    // BLOCKED ACCOUNT APPEAL
    // =========================================================

    @PostMapping("/blocked-account")
    public ProblemReport submitBlockedAccountReport(
            @RequestBody BlockedAccountReportRequest request,
            HttpServletRequest httpRequest
    ) {

        // -----------------------------------------------------
        // GET SESSION
        // -----------------------------------------------------

        var session =
                httpRequest.getSession(false);

        if (session == null) {
            throw new RuntimeException(
                    "Blocked account session not found. Please try signing in again."
            );
        }

        Object sessionValue =
                session.getAttribute(
                        BlockedAccountSession.BLOCKED_USER_ID
                );

        if (sessionValue == null) {
            throw new RuntimeException(
                    "Blocked account session not found. Please try signing in again."
            );
        }

        // -----------------------------------------------------
        // GET USER ID
        // -----------------------------------------------------

        Long userId;

        try {
            userId =
                    Long.parseLong(
                            sessionValue.toString()
                    );
        } catch (NumberFormatException ex) {
            throw new RuntimeException(
                    "Invalid blocked account session."
            );
        }

        // -----------------------------------------------------
        // FIND USER
        // -----------------------------------------------------

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Blocked user account not found."
                                )
                        );

        // -----------------------------------------------------
        // VERIFY BLOCKED
        // -----------------------------------------------------

        if (
                !Boolean.TRUE.equals(
                        user.getBlocked()
                )
        ) {
            throw new RuntimeException(
                    "This account is no longer blocked."
            );
        }

        // -----------------------------------------------------
        // VALIDATE MESSAGE
        // -----------------------------------------------------

        if (
                request.getMessage() == null ||
                        request.getMessage().trim().isEmpty()
        ) {
            throw new RuntimeException(
                    "Please enter a message."
            );
        }

        String message =
                request.getMessage().trim();

        if (message.length() > 2000) {
            throw new RuntimeException(
                    "Message cannot exceed 2000 characters."
            );
        }

        // -----------------------------------------------------
        // CREATE REPORT
        // -----------------------------------------------------

        ProblemReport report =
                new ProblemReport();

        report.setUser(user);

        report.setMessage(
                "[BLOCKED ACCOUNT APPEAL]\n\n"
                        + message
        );

        ProblemReport savedReport =
                reportRepository.save(report);

        // -----------------------------------------------------
        // CLEAR TEMPORARY SESSION
        // -----------------------------------------------------

        session.removeAttribute(
                BlockedAccountSession.BLOCKED_USER_ID
        );

        return savedReport;
    }

    // =========================================================
    // GET ALL REPORTS
    // =========================================================

    @GetMapping
    public Page<ProblemReport> getAllReports(
            Pageable pageable
    ) {

        return reportRepository
                .findAllByOrderByCreatedAtDesc(
                        pageable
                );
    }

    // =========================================================
    // RESOLVE REPORT
    // =========================================================

    @PutMapping("/{id}/resolve")
    public ProblemReport resolveReport(
            @PathVariable Long id
    ) {

        ProblemReport report =
                reportRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Report not found"
                                )
                        );

        report.setStatus(
                ProblemReport.Status.RESOLVED
        );

        return reportRepository.save(report);
    }

    // =========================================================
    // NORMAL REPORT REQUEST
    // =========================================================

    public static class ReportRequest {

        private String message;

        public String getMessage() {
            return message;
        }

        public void setMessage(
                String message
        ) {
            this.message = message;
        }
    }

    // =========================================================
    // BLOCKED ACCOUNT REQUEST
    // =========================================================

    public static class BlockedAccountReportRequest {

        private String message;

        public String getMessage() {
            return message;
        }

        public void setMessage(
                String message
        ) {
            this.message = message;
        }
    }
}
