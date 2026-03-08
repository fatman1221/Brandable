package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminCourseUpsertRequest {
    @NotBlank
    private String courseNo;
    @NotBlank
    private String courseName;
    @NotNull
    private BigDecimal credit;
    @NotNull
    private Long teacherId;
    @NotBlank
    private String term;
    @NotBlank
    private String status;
}
