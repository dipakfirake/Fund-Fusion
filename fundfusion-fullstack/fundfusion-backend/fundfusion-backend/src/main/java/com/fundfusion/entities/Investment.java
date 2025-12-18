package com.fundfusion.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "investments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User investor; // User who invested

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project; // Project being invested in

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "plan_id", nullable = false)
    private InvestmentPlan plan; // Selected investment plan

    @Column(nullable = false)
    private Double investedAmount; // Initial investment amount

    @Column(nullable = false)
    private Double annualReturnPercentage; // Return percentage per year

    @Column(nullable = false)
    private Integer investmentDurationYears; // Duration of investment in years

    @Column(nullable = false)
    private LocalDateTime investmentDate; // Date of investment

    @Column(nullable = false)
    private LocalDateTime maturityDate; // Date when investment matures

    private Double totalReturnAmount; // Calculated total return (principal + interest)

    private String status = "ACTIVE"; // ACTIVE, MATURED, WITHDRAWN

    @Column(nullable = false)
    private Double currentValue; // Current value of investment (updated periodically)
}
