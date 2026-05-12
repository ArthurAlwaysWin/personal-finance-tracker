package com.finance.tracker.budget.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateBudgetRequest(
    @NotNull(message = "must not be null")
    Long categoryId,

    @NotBlank(message = "must not be blank")
    @Size(max = 7, message = "must be at most 7 characters")
    String yearMonth,

    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.01", message = "must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal amount
) {}
