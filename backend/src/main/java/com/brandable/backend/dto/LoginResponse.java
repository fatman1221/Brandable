package com.brandable.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String role;
    private Map<String, Object> userInfo;
}
