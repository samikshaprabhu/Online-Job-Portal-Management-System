package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_job_seeker", columnNames = {"job_id", "seeker_id"}),
        indexes = @Index(name = "idx_app_status", columnList = "status"))
@Getter @Setter @NoArgsConstructor
public class Application {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "job_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Job job;
    @ManyToOne(optional = false) @JoinColumn(name = "seeker_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User seeker;
    @ManyToOne(optional = false) @JoinColumn(name = "resume_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Resume resume;
    @Column(name = "cover_letter", length = 2000) private String coverLetter;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.APPLIED;
    @Column(name = "applied_at", nullable = false) private LocalDateTime appliedAt = LocalDateTime.now();
}
