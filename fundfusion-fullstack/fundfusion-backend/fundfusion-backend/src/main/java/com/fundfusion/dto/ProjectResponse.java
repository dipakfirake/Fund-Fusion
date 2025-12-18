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
public class ProjectResponse {
    private Long id;
    private String title;
    private String description;
    private Double targetAmount;
    private Double raisedAmount;
    private LocalDateTime createdAt;
    private Long ownerId;
    private String ownerName;
    private Boolean isInvestmentOpportunity;
    private Double profitPercentagePerAnnum;
    private Long totalShares;
    private Long soldShares;
    private Double sharePrice;
}
