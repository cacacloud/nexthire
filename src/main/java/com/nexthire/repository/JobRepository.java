package com.nexthire.repository;

import com.nexthire.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findAllByCreatedByIdOrderByCreatedAtDesc(Long userId);

    long countByCreatedById(Long userId);

    long countByCreatedByIdAndStatus(Long userId, String status);

    boolean existsByCompanyIdAndCreatedById(Long companyId, Long userId);
}