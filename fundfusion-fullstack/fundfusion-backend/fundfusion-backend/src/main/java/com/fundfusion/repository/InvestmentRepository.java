package com.fundfusion.repository;

import com.fundfusion.entities.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {
    List<Investment> findByInvestorId(Long userId);
    List<Investment> findByProjectId(Long projectId);
    List<Investment> findByInvestorIdAndStatus(Long userId, String status);
}
