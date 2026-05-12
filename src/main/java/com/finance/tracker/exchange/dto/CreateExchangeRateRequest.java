package com.finance.tracker.exchange.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateExchangeRateRequest(
    @NotBlank(message = "Source currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    String fromCurrency,

    @NotBlank(message = "Target currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    String toCurrency,

    @NotNull(message = "Exchange rate is required")
    @DecimalMin(value = "0.000001", message = "Rate must be greater than 0")
    BigDecimal rate
) {}