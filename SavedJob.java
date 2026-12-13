package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "saved_jobs",
        uniqueConstraints = @UniqueConstraint(name = "uk_saved_user_job", columnNames = {"user_id", "job_id"}))
@Getter @Setter @NoArgsConstructor
public class SavedJob {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "user_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;
    @ManyToOne(optional = false) @JoinColumn(name = "job_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Job job;
    @Column(name = "saved_at", nullable = false) private LocalDateTime savedAt = LocalDateTime.now();
}
