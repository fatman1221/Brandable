package com.brandable.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePostRequest {
    @NotNull
    private Long sectionId;
    @NotBlank
    private String title;
    @NotBlank
    private String content;
}
