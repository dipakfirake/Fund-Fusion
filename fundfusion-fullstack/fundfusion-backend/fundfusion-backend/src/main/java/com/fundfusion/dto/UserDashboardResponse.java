package com.fundfusion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDashboardResponse {
    private Long userId;
    private String userName;
    private String userEmail;
    private Integer totalInvestments;
    private Double totalInvestedAmount;
    private Double totalCurrentValue;
    private Double totalCurrentProfit; // totalCurrentValue - totalInvestedAmount
    private Double profitPercentage; // (totalCurrentProfit / totalInvestedAmount) * 100
    private List<InvestmentResponse> investments;
    private List<ProjectResponse> recommendedProjects; // Investment opportunities
    private List<InvestmentPlanResponse> availablePlans; // Active investment plans
}
