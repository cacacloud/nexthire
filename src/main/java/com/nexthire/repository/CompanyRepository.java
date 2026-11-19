package com.nexthire.repository;
import com.nexthire.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CompanyRepository extends JpaRepository<Company,Long>{ List<Company> findAllByCreatedByIdOrderByNameAsc(Long userId); }
