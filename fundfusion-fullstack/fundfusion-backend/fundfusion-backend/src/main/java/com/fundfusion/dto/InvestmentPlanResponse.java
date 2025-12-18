package com.fundfusion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentPlanResponse {
    private Long id;
    private Integer durationYears;
    private Double returnPercentagePerAnnum;
    private String planName;
    private String description;
    private Boolean isActive;
}
