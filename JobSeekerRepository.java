package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface JobSeekerRepository extends JpaRepository<JobSeeker, Long> {
    Optional<JobSeeker> findByUserId(Long userId);
}
