package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminUserUpsertRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String fullName;
    @NotBlank
    private String roleCode;
    private String department;
    private Long merchantId;
    @NotBlank
    private String status;
}
