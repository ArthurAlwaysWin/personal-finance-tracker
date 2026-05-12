package com.finance.tracker.account.dto;

import com.finance.tracker.account.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request object for updating an account")
public record UpdateAccountRequest(
    @Schema(description = "Account name", example = "Main Bank Card", required = true)
    @NotBlank(message = "must not be blank")
    @Size(max = 100, message = "must be at most 100 characters")
    String name,

    @Schema(description = "Account type", example = "BANK_CARD", required = true)
    @NotNull(message = "must not be null")
    AccountType accountType,

    @Schema(description = "Initial balance", example = "1000.00", required = true)
    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "must not be negative")
    @Digits(integer = 15, fraction = 4, message = "invalid numeric format")
    BigDecimal initialBalance,

    @Schema(description = "Currency code", example = "CNY")
    @Pattern(regexp = "AUD|CNY|USD|EUR|GBP", message = "Currency must be one of: AUD, CNY, USD, EUR, GBP")
    String currency
) {}
