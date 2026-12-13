package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "companies")
@Getter @Setter @NoArgsConstructor
public class Company {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(length = 150) private String website;
    @Column(length = 100) private String industry;
    @Column(length = 100) private String location;
    @Column(name = "company_size", length = 50) private String companySize;
    @Column(length = 2000) private String description;
    @Column(name = "logo_path") private String logoPath;
}
