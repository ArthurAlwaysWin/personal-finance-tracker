package com.finance.tracker.transaction.dto;

import com.finance.tracker.transaction.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionRequest(
    @NotNull(message = "must not be null")
    TransactionType type,

    @NotNull(message = "must not be null")
    @Positive(message = "must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal amount,

    @NotNull(message = "must not be null")
    Long categoryId,

    @NotNull(message = "must not be null")
    Long accountId,

    @NotNull(message = "must not be null")
    LocalDate date,

    @Size(max = 500, message = "must be at most 500 characters")
    String notes
) {}
