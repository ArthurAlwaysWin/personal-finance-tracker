package com.finance.tracker.exchange;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findByUserIdAndFromCurrencyAndToCurrencyAndActive(Long userId, String fromCurrency, String toCurrency, boolean active);

    List<ExchangeRate> findByUserIdAndActive(Long userId, boolean active);

    Optional<ExchangeRate> findByIdAndUserId(Long id, Long userId);
}
