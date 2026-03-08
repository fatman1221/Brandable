package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeacherGradeUpsertRequest {
    @NotNull
    private Long studentId;
    @NotNull
    private Long courseId;
    @NotBlank
    private String term;
    @NotNull
    private Double score;
    @NotNull
    private Double gpa;
}
