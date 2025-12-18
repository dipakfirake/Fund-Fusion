package com.fundfusion.service;

import com.fundfusion.dto.*;
import java.util.List;

public interface InvestmentService {
    
    // Investment operations
    InvestmentResponse createInvestment(Long userId, CreateInvestmentRequest request);
    List<InvestmentResponse> getUserInvestments(Long userId);
    List<InvestmentResponse> getProjectInvestments(Long projectId);
    UserDashboardResponse getUserDashboard(Long userId);
    
    // Investment plan operations
    List<InvestmentPlanResponse> getAllInvestmentPlans();
    InvestmentPlanResponse createInvestmentPlan(InvestmentPlanResponse planResponse);
    
    // Calculate returns
    Double calculateReturnAmount(Double principal, Double annualRate, Integer years);
    Double calculateCurrentValue(Double principal, Double annualRate, Integer yearsInvested);
}
