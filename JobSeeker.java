package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "job_seekers")
@Getter @Setter @NoArgsConstructor
public class JobSeeker {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false) @JoinColumn(name = "user_id", unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;
    @Column(length = 150) private String headline;
    @Column(length = 100) private String location;
    @Column(length = 1000) private String skills;      // comma separated
    @Column(length = 1000) private String education;   // e.g. "MCA - XYZ University (2026); BCA - ..."
    @Column(name = "experience_years") private Integer experienceYears = 0;
    @Column(length = 2000) private String about;
}
