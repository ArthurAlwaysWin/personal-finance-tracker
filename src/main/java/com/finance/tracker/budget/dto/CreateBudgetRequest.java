package com.finance.tracker.budget.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request object for creating or updating a budget")
public record CreateBudgetRequest(
    @Schema(description = "Category ID", example = "1", required = true)
    @NotNull(message = "must not be null")
    Long categoryId,

    @Schema(description = "Year and month (YYYY-MM)", example = "2026-05", required = true)
    @NotBlank(message = "must not be blank")
    @Size(max = 7, message = "must be at most 7 characters")
    String yearMonth,

    @Schema(description = "Budget amount", example = "5000.00", required = true)
    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.01", message = "must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal amount
) {}
