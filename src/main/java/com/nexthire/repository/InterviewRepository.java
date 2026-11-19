package com.nexthire.repository;
import com.nexthire.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface InterviewRepository extends JpaRepository<Interview,Long>{ List<Interview> findAllByApplicationJobCreatedByIdOrderByScheduledAtAsc(Long userId); }
