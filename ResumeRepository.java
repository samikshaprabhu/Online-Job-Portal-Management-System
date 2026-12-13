package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findFirstByUserIdOrderByUploadedAtDesc(Long userId);
}
