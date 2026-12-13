package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface JobReportRepository extends JpaRepository<JobReport, Long> {
    List<JobReport> findAllByOrderByCreatedAtDesc();
    long countByResolvedFalse();
    boolean existsByJobIdAndReporterId(Long jobId, Long reporterId);
}
