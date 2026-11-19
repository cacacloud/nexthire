package com.nexthire.repository;
import com.nexthire.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CandidateRepository extends JpaRepository<Candidate,Long>{ Optional<Candidate> findByEmailIgnoreCase(String email); }
