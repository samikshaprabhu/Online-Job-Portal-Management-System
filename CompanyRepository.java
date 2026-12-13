package com.jobnest.repository;

import com.jobnest.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    long count();
}
