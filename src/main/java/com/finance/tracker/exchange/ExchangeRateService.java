package com.finance.tracker.exchange;

import com.finance.tracker.exchange.dto.CreateExchangeRateRequest;
import com.finance.tracker.exchange.dto.CurrencyConversionResponse;
import com.finance.tracker.exchange.dto.ExchangeRateResponse;
import com.finance.tracker.exchange.dto.UpdateExchangeRateRequest;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final UserRepository userRepository;

    public ExchangeRateResponse create(Long userId, CreateExchangeRateRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        String fromCurrency = request.fromCurrency().toUpperCase();
        String toCurrency = request.toCurrency().toUpperCase();

        exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(
                userId, fromCurrency, toCurrency, true)
            .ifPresent(existing -> {
                throw new IllegalStateException("Exchange rate already exists for " +
                    fromCurrency + " -> " + toCurrency);
            });

        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setUser(user);
        exchangeRate.setFromCurrency(fromCurrency);
        exchangeRate.setToCurrency(toCurrency);
        exchangeRate.setRate(request.rate());
        exchangeRate.setActive(true);

        ExchangeRate saved = exchangeRateRepository.save(exchangeRate);
        log.info("Created exchange rate: {} -> {} = {}", saved.getFromCurrency(), saved.getToCurrency(), saved.getRate());
        return ExchangeRateResponse.from(saved);
    }

    public ExchangeRateResponse update(Long userId, Long id, UpdateExchangeRateRequest request) {
        ExchangeRate exchangeRate = exchangeRateRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Exchange rate not found: " + id));

        exchangeRate.setRate(request.rate());
        exchangeRate.setActive(request.active());

        ExchangeRate saved = exchangeRateRepository.save(exchangeRate);
        log.info("Updated exchange rate: {} -> {} = {} (active: {})",
            saved.getFromCurrency(), saved.getToCurrency(), saved.getRate(), saved.isActive());
        return ExchangeRateResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ExchangeRateResponse> findAll(Long userId) {
        return exchangeRateRepository.findByUserIdAndActive(userId, true).stream()
            .map(ExchangeRateResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public CurrencyConversionResponse convert(Long userId, String fromCurrency, String toCurrency, BigDecimal amount) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return new CurrencyConversionResponse(fromCurrency, toCurrency, amount, amount, BigDecimal.ONE);
        }

        BigDecimal rate = findConversionRate(userId, fromCurrency, toCurrency);
        BigDecimal converted = amount.multiply(rate).setScale(4, RoundingMode.HALF_UP);

        return new CurrencyConversionResponse(fromCurrency, toCurrency, amount, converted, rate);
    }

    @Transactional(readOnly = true)
    public BigDecimal convertToPrimaryCurrency(Long userId, String fromCurrency, BigDecimal amount) {
        if ("AUD".equalsIgnoreCase(fromCurrency)) {
            return amount;
        }
        CurrencyConversionResponse response = convert(userId, fromCurrency, "AUD", amount);
        return response.convertedAmount();
    }

    private BigDecimal findConversionRate(Long userId, String fromCurrency, String toCurrency) {
        String from = fromCurrency.toUpperCase();
        String to = toCurrency.toUpperCase();

        return exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(userId, from, to, true)
            .map(ExchangeRate::getRate)
            .or(() -> exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(userId, to, from, true)
                .map(rate -> BigDecimal.ONE.divide(rate.getRate(), 6, RoundingMode.HALF_UP)))
            .or(() -> tryCrossCurrencyConversion(userId, from, to))
            .orElseThrow(() -> new EntityNotFoundException(
                "No exchange rate found for " + from + " -> " + to));
    }

    private java.util.Optional<BigDecimal> tryCrossCurrencyConversion(Long userId, String from, String to) {
        return exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(userId, from, "AUD", true)
            .flatMap(fromAud -> exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(userId, "AUD", to, true)
                .map(audTo -> fromAud.getRate().multiply(audTo.getRate())))
            .or(() -> exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(userId, from, "AUD", true)
                .flatMap(fromAud -> exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(userId, to, "AUD", true)
                    .map(toAud -> fromAud.getRate().divide(toAud.getRate(), 6, RoundingMode.HALF_UP))));
    }
}
