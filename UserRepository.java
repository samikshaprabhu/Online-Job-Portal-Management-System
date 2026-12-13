package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRoleName(String roleName);
    long countByStatus(UserStatus status);
    List<User> findAllByOrderByCreatedAtDesc();
}
