package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);
    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
    List<Job> findAllByOrderByCreatedAtDesc();
    long countByStatus(JobStatus status);
    long countByRecruiterId(Long recruiterId);
    long countByRecruiterIdAndStatus(Long recruiterId, JobStatus status);
}
