package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "jobs", indexes = {
        @Index(name = "idx_jobs_status", columnList = "status"),
        @Index(name = "idx_jobs_location", columnList = "location"),
        @Index(name = "idx_jobs_title", columnList = "title")})
@Getter @Setter @NoArgsConstructor
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150) private String title;
    @Column(nullable = false, length = 5000) private String description;
    @Column(nullable = false, length = 100) private String location;
    @Column(name = "job_type", nullable = false, length = 30) private String jobType;           // Full-time, Part-time, Internship, Contract, Remote
    @Column(name = "experience_level", length = 30) private String experienceLevel;             // Fresher, 1-3 years, ...
    @Column(length = 100) private String category;
    @Column(name = "salary_min") private Integer salaryMin;
    @Column(name = "salary_max") private Integer salaryMax;
    @Column(length = 500) private String skills;
    private Integer openings = 1;
    private LocalDate deadline;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private JobStatus status = JobStatus.OPEN;
    @ManyToOne(optional = false) @JoinColumn(name = "company_id")
    private Company company;
    @ManyToOne(optional = false) @JoinColumn(name = "recruiter_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Recruiter recruiter;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
}
