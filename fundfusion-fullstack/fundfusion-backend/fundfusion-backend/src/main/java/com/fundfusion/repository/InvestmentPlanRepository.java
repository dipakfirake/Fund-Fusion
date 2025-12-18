package com.fundfusion.repository;

import com.fundfusion.entities.InvestmentPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvestmentPlanRepository extends JpaRepository<InvestmentPlan, Long> {
    List<InvestmentPlan> findByIsActiveTrue();
    InvestmentPlan findByPlanName(String planName);
}
