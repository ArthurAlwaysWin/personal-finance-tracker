package com.finance.tracker.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request object for updating a category")
public record UpdateCategoryRequest(
    @Schema(description = "Category name (Chinese)", example = "餐饮", required = true)
    @NotBlank(message = "must not be blank")
    @Size(max = 50, message = "must be at most 50 characters")
    String name,

    @Schema(description = "Category name (English)", example = "Food", required = true)
    @NotBlank(message = "must not be blank")
    @Size(max = 50, message = "must be at most 50 characters")
    String nameEn,

    @Schema(description = "Category icon", example = "utensils")
    @Size(max = 50, message = "must be at most 50 characters")
    String icon
) {}
