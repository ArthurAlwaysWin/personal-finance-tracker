package com.finance.tracker.category.dto;

import com.finance.tracker.category.Category;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Category response object")
public record CategoryResponse(
    @Schema(description = "Category ID", example = "1")
    Long id,

    @Schema(description = "Category name (Chinese)", example = "餐饮")
    String name,

    @Schema(description = "Category name (English)", example = "Food")
    String nameEn,

    @Schema(description = "Category type", example = "EXPENSE")
    String type,

    @Schema(description = "Category icon", example = "utensils")
    String icon,

    @Schema(description = "Whether category is default", example = "true")
    boolean isDefault,

    @Schema(description = "Creation timestamp")
    LocalDateTime createdAt,

    @Schema(description = "Last update timestamp")
    LocalDateTime updatedAt
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getNameEn(),
            category.getType().name(),
            category.getIcon(),
            category.isDefault(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }
}
