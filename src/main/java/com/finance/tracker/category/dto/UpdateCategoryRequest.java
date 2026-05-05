package com.finance.tracker.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
    @NotBlank(message = "must not be blank")
    @Size(max = 50, message = "must be at most 50 characters")
    String name,

    @NotBlank(message = "must not be blank")
    @Size(max = 50, message = "must be at most 50 characters")
    String nameEn,

    @Size(max = 50, message = "must be at most 50 characters")
    String icon
) {}
