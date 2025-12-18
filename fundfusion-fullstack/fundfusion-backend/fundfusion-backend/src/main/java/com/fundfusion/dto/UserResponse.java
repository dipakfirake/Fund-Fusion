package com.fundfusion.dto;

import java.util.List;

import lombok.Data;
@Data
public class UserResponse {
    private Long id;
    private String email;
    private String name;
    private List<String> roles;

    
}
