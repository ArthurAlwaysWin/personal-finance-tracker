package com.finance.tracker.budget.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request object for updating a budget")
public record UpdateBudgetRequest(
    @Schema(description = "Budget amount", example = "5000.00", required = true)
    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.01", message = "must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal amount
) {}
