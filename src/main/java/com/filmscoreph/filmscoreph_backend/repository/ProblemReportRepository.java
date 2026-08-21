package com.filmscoreph.filmscoreph_backend.repository;

import com.filmscoreph.filmscoreph_backend.model.ProblemReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemReportRepository extends JpaRepository<ProblemReport, Long> {
    Page<ProblemReport> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(ProblemReport.Status status);
}