package com.fundfusion.dto;

import java.util.List;

import lombok.Data;
@Data
public class AdminUpdateUserRequest {
    private String name;
    private String email;
    private List<String> roles;

}
