package com.finance.tracker.exchange.dto;

import com.finance.tracker.exchange.ExchangeRate;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExchangeRateResponse(
    Long id,
    String fromCurrency,
    String toCurrency,
    BigDecimal rate,
    boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static ExchangeRateResponse from(ExchangeRate exchangeRate) {
        return new ExchangeRateResponse(
            exchangeRate.getId(),
            exchangeRate.getFromCurrency(),
            exchangeRate.getToCurrency(),
            exchangeRate.getRate(),
            exchangeRate.isActive(),
            exchangeRate.getCreatedAt(),
            exchangeRate.getUpdatedAt()
        );
    }
}