package com.finance.tracker.dashboard;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.account.AccountType;
import com.finance.tracker.dashboard.dto.DashboardResponse;
import com.finance.tracker.exchange.ExchangeRateService;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboard_ShouldIncludeInitialBalanceAndUseMonthlySumsExcludingTransfers() {
        Long userId = 1L;
        Account account = new Account("Bank", AccountType.BANK_CARD, new BigDecimal("1000.00"), "AUD");
        ReflectionTestUtils.setField(account, "id", 1L);

        when(accountRepository.findByUserId(userId, Pageable.unpaged()))
            .thenReturn(new PageImpl<>(List.of(account)));
        when(accountRepository.findByIdAndUserId(1L, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.sumAmountByAccountIdAndType(1L, TransactionType.INCOME))
            .thenReturn(new BigDecimal("250.00"));
        when(transactionRepository.sumAmountByAccountIdAndType(1L, TransactionType.EXPENSE))
            .thenReturn(new BigDecimal("100.00"));
        when(exchangeRateService.convertToPrimaryCurrency(userId, "AUD", new BigDecimal("1150.00")))
            .thenReturn(new BigDecimal("1150.00"));
        when(transactionRepository.sumByUserAndTypeAndDateRangeExcludingTransfers(
            any(), any(), any(), any()))
            .thenReturn(new BigDecimal("500.00"))
            .thenReturn(new BigDecimal("200.00"));

        DashboardResponse response = dashboardService.getDashboard(userId);

        assertEquals(new BigDecimal("1150.0000"), response.totalBalanceAUD());
        assertEquals(new BigDecimal("1150.00"), response.balancesByCurrency().get("AUD"));
        assertEquals(new BigDecimal("500.00"), response.monthlyIncome());
        assertEquals(new BigDecimal("200.00"), response.monthlyExpense());
        verify(transactionRepository).sumByUserAndTypeAndDateRangeExcludingTransfers(
            any(), org.mockito.ArgumentMatchers.eq(TransactionType.INCOME), any(), any());
    }
}
