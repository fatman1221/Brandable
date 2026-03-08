package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminMerchantUpsertRequest {
    @NotBlank
    private String name;
    @NotNull
    private Long typeId;
    private String phone;
    private String address;
    private String businessHours;
    @NotBlank
    private String status;
    private Integer sortNo;
}
