package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateReservationRequest {
    @NotNull
    private Long merchantId;
    @NotBlank
    private String reserveTime;
    @NotNull
    private Integer peopleCount;
    private String remark;
}
