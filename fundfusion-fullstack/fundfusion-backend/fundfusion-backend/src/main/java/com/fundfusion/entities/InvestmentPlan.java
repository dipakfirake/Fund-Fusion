package com.fundfusion.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "investment_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer durationYears; // Duration in years (1, 3, 5, etc.)

    @Column(nullable = false)
    private Double returnPercentagePerAnnum; // Annual return percentage (e.g., 7.0 for 7%)

    @Column(nullable = false)
    private String planName; // e.g., "7% - 1 Year", "10% - 3 Years"

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean isActive = true;
}
