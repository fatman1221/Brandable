package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminForumModerateRequest {
    @NotBlank
    private String status;
}
