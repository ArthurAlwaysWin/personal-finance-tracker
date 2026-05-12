package com.finance.tracker.budget.dto;

import com.finance.tracker.budget.Budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public record BudgetResponse(
    Long id,
    Long categoryId,
    String categoryName,
    String yearMonth,
    BigDecimal amount,
    BigDecimal spent,
    BigDecimal remaining,
    Double progressPercentage,
    LocalDateTime createdAt,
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
