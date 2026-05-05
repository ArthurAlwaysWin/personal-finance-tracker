package com.finance.tracker.category.dto;

import com.finance.tracker.category.Category;

import java.time.LocalDateTime;

public record CategoryResponse(
    Long id,
    String name,
    String nameEn,
    String type,
    String icon,
    boolean isDefault,
    LocalDateTime createdAt,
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
