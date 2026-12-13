package com.jobnest.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;

public enum ApplicationStatus { APPLIED, UNDER_REVIEW, SHORTLISTED, REJECTED, HIRED }
