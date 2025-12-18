package com.fundfusion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateInvestmentRequest {
    private Long projectId;
    private Long planId;
    private Double investedAmount;
}
