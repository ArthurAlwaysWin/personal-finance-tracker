package com.finance.tracker.exchange.dto;

import java.math.BigDecimal;

public record CurrencyConversionResponse(
    String fromCurrency,
    String toCurrency,
    BigDecimal originalAmount,
    BigDecimal convertedAmount,
    BigDecimal rateUsed
) {}