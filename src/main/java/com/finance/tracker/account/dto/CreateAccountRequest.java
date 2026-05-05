package com.finance.tracker.account.dto;

import com.finance.tracker.account.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateAccountRequest(
    @NotBlank(message = "must not be blank")
    @Size(max = 100, message = "must be at most 100 characters")
    String name,

    @NotNull(message = "must not be null")
    AccountType accountType,

    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "must not be negative")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal initialBalance,

    @Size(max = 10, message = "must be at most 10 characters")
    String currency
) {}
