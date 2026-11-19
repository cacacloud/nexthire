package com.nexthire.repository;
import com.nexthire.entity.RecruitmentApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RecruitmentApplicationRepository extends JpaRepository<RecruitmentApplication,Long>{
 List<RecruitmentApplication> findAllByJobCreatedByIdOrderByAppliedAtDesc(Long userId);
 boolean existsByCandidateId(Long candidateId);
 long countByJobCreatedById(Long userId);
 long countByJobCreatedByIdAndStatus(Long userId,String status);
}
