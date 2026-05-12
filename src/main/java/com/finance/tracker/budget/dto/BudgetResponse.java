package com.finance.tracker.budget.dto;

import com.finance.tracker.budget.Budget;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Schema(description = "Budget response object")
public record BudgetResponse(
    @Schema(description = "Budget ID", example = "1")
    Long id,

    @Schema(description = "Category ID", example = "1")
    Long categoryId,

    @Schema(description = "Category name", example = "Food")
    String categoryName,

    @Schema(description = "Year and month (YYYY-MM)", example = "2026-05")
    String yearMonth,

    @Schema(description = "Budget amount", example = "5000.00")
    BigDecimal amount,

    @Schema(description = "Amount spent", example = "3500.00")
    BigDecimal spent,

    @Schema(description = "Remaining amount", example = "1500.00")
    BigDecimal remaining,

    @Schema(description = "Progress percentage", example = "70.0")
    Double progressPercentage,

    @Schema(description = "Creation timestamp")
    LocalDateTime createdAt,

    @Schema(description = "Last update timestamp")
    LocalDateTime updatedAt
) {
    public static BudgetResponse from(Budget budget, BigDecimal spent) {
        BigDecimal remaining = budget.getAmount().subtract(spent);
        double progress = budget.getAmount().signum() > 0
            ? spent.divide(budget.getAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue()
            : 0.0;
        return new BudgetResponse(
            budget.getId(),
            budget.getCategory().getId(),
            budget.getCategory().getName(),
            budget.getYearMonth(),
            budget.getAmount(),
            spent,
            remaining,
            progress,
            budget.getCreatedAt(),
            budget.getUpdatedAt()
        );
    }
}
