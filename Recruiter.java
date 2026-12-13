package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "recruiters")
@Getter @Setter @NoArgsConstructor
public class Recruiter {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false) @JoinColumn(name = "user_id", unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;
    @ManyToOne(optional = false) @JoinColumn(name = "company_id")
    private Company company;
    @Column(length = 100) private String designation;
}
