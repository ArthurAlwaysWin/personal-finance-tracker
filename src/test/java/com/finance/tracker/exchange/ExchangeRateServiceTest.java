package com.finance.tracker.exchange;

import com.finance.tracker.exchange.dto.CreateExchangeRateRequest;
import com.finance.tracker.exchange.dto.ExchangeRateResponse;
import com.finance.tracker.exchange.dto.UpdateExchangeRateRequest;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private ExchangeRateRepository exchangeRateRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExchangeRateService exchangeRateService;

    @Test
    void create_ShouldAttachAuthenticatedUserAndNormalizeCurrencies() {
        Long userId = 1L;
        User user = new User();
        user.setUsername("testuser");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(exchangeRateRepository.findByUserIdAndFromCurrencyAndToCurrencyAndActive(
            userId, "USD", "AUD", true)).thenReturn(Optional.empty());
        when(exchangeRateRepository.save(org.mockito.ArgumentMatchers.any(ExchangeRate.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ExchangeRateResponse response = exchangeRateService.create(
            userId, new CreateExchangeRateRequest("usd", "aud", new BigDecimal("1.500000")));

        ArgumentCaptor<ExchangeRate> captor = ArgumentCaptor.forClass(ExchangeRate.class);
        verify(exchangeRateRepository).save(captor.capture());
        ExchangeRate saved = captor.getValue();

        assertSame(user, saved.getUser());
        assertEquals("USD", saved.getFromCurrency());
        assertEquals("AUD", saved.getToCurrency());
        assertEquals("USD", response.fromCurrency());
    }

    @Test
    void update_ShouldOnlyUpdateAuthenticatedUsersRate() {
        Long userId = 1L;
        Long rateId = 10L;
        ExchangeRate rate = new ExchangeRate();
        rate.setFromCurrency("USD");
        rate.setToCurrency("AUD");
        rate.setRate(new BigDecimal("1.400000"));
        rate.setActive(true);

        when(exchangeRateRepository.findByIdAndUserId(rateId, userId)).thenReturn(Optional.of(rate));
        when(exchangeRateRepository.save(rate)).thenReturn(rate);

        exchangeRateService.update(userId, rateId, new UpdateExchangeRateRequest(new BigDecimal("1.600000"), false));

        assertEquals(new BigDecimal("1.600000"), rate.getRate());
        assertFalse(rate.isActive());
        verify(exchangeRateRepository).findByIdAndUserId(rateId, userId);
    }

    @Test
    void update_WithOtherUsersRate_ShouldThrowNotFound() {
        when(exchangeRateRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
            exchangeRateService.update(1L, 10L, new UpdateExchangeRateRequest(new BigDecimal("1.600000"), true)));
    }
}
