package com.fundfusion.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;

    @Column(length=1000)
    private String description;
    private Double targetAmount;
    private Double raisedAmount;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id")
    private User owner;

    // Investment opportunity fields
    @Column(nullable = false)
    private Boolean isInvestmentOpportunity = false; // Flag if this is an investment opportunity

    @Column(nullable = false)
    private Double profitPercentagePerAnnum = 0.0; // Annual profit percentage for investors

    @Column(nullable = false)
    private Long totalShares = 0L; // Total shares available for investment

    @Column(nullable = false)
    private Long soldShares = 0L; // Shares sold so far

    @Column(nullable = false)
    private Double sharePrice = 0.0; // Price per share

    @PrePersist
    public void prePersist(){
        this.createdAt = LocalDateTime.now();
        if(this.raisedAmount==null) this.raisedAmount = 0.0;
        if(this.isInvestmentOpportunity == null) this.isInvestmentOpportunity = false;
        if(this.profitPercentagePerAnnum == null) this.profitPercentagePerAnnum = 0.0;
        if(this.totalShares == null) this.totalShares = 0L;
        if(this.soldShares == null) this.soldShares = 0L;
        if(this.sharePrice == null) this.sharePrice = 0.0;
    }
}
