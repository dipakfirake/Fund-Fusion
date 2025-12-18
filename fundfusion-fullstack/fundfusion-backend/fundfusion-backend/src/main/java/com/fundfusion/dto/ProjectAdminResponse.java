package com.fundfusion.dto;

import java.time.LocalDateTime;

import lombok.Data;
@Data
public class ProjectAdminResponse {
    private Long id;
    private String title;
    private String description;
    private Double targetAmount;
    private Double raisedAmount;
    private LocalDateTime createdAt;
    private Long ownerId;
    private String ownerName;
    private String ownerEmail;

    
}
