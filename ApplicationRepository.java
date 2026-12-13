package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByJobIdAndSeekerId(Long jobId, Long seekerId);
    List<Application> findBySeekerIdOrderByAppliedAtDesc(Long seekerId);
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);
    List<Application> findByJobRecruiterIdOrderByAppliedAtDesc(Long recruiterId);
    List<Application> findAllByOrderByAppliedAtDesc();
    long countByStatus(ApplicationStatus status);
    long countBySeekerId(Long seekerId);
    long countBySeekerIdAndStatus(Long seekerId, ApplicationStatus status);
    long countByJobRecruiterId(Long recruiterId);
    long countByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status);
    long countByJobId(Long jobId);
    boolean existsByResumeIdAndJobRecruiterUserId(Long resumeId, Long recruiterUserId);
}
