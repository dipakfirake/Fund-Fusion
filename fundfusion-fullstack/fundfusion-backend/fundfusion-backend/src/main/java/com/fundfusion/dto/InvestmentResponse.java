package com.fundfusion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentResponse {
    private Long id;
    private Long investorId;
    private String investorName;
    private Long projectId;
    private String projectTitle;
    private Double investedAmount;
    private Double annualReturnPercentage;
    private Integer investmentDurationYears;
    private LocalDateTime investmentDate;
    private LocalDateTime maturityDate;
    private Double totalReturnAmount;
    private Double currentValue;
    private String status;
    private Double currentProfit; // Current profit = currentValue - investedAmount
}
