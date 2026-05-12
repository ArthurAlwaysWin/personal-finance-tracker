package com.finance.tracker.transaction.dto;

import com.finance.tracker.transaction.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request object for creating a transaction")
public record CreateTransactionRequest(
    @Schema(description = "Transaction type", example = "EXPENSE", required = true)
    @NotNull(message = "must not be null")
    TransactionType type,

    @Schema(description = "Transaction amount", example = "150.00", required = true)
    @NotNull(message = "must not be null")
    @Positive(message = "must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal amount,

    @Schema(description = "Category ID", example = "1", required = true)
    @NotNull(message = "must not be null")
    Long categoryId,

    @Schema(description = "Account ID", example = "1", required = true)
    @NotNull(message = "must not be null")
    Long accountId,

    @Schema(description = "Transaction date", example = "2026-05-12", required = true)
    @NotNull(message = "must not be null")
    LocalDate date,

    @Schema(description = "Optional notes", example = "Grocery shopping")
    @Size(max = 500, message = "must be at most 500 characters")
    String notes
) {}
