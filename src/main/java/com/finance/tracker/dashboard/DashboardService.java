package com.finance.tracker.dashboard;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.dashboard.dto.DashboardResponse;
import com.finance.tracker.exchange.ExchangeRateService;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateService exchangeRateService;

    public DashboardResponse getDashboard(Long userId) {
        List<Account> accounts = accountRepository.findByUserId(userId, org.springframework.data.domain.Pageable.unpaged()).getContent();

        BigDecimal totalBalanceAUD = BigDecimal.ZERO;
        Map<String, BigDecimal> balancesByCurrency = new HashMap<>();

        for (Account account : accounts) {
            BigDecimal balance = computeAccountBalance(userId, account.getId());
            String currency = account.getCurrency();

            balancesByCurrency.merge(currency, balance, BigDecimal::add);

            try {
                BigDecimal balanceAUD = exchangeRateService.convertToPrimaryCurrency(userId, currency, balance);
                totalBalanceAUD = totalBalanceAUD.add(balanceAUD);
            } catch (Exception e) {
                log.warn("Cannot convert {} {} to AUD: {}", balance, currency, e.getMessage());
            }
        }

        totalBalanceAUD = totalBalanceAUD.setScale(4, RoundingMode.HALF_UP);

        YearMonth currentMonth = YearMonth.now();
        LocalDate monthStart = currentMonth.atDay(1);
        LocalDate monthEnd = currentMonth.atEndOfMonth();

        BigDecimal monthlyIncome = transactionRepository.sumByUserAndTypeAndDateRangeExcludingTransfers(
            userId, TransactionType.INCOME, monthStart, monthEnd);
        BigDecimal monthlyExpense = transactionRepository.sumByUserAndTypeAndDateRangeExcludingTransfers(
            userId, TransactionType.EXPENSE, monthStart, monthEnd);

        return new DashboardResponse(
            totalBalanceAUD,
            balancesByCurrency,
            accounts.size(),
            monthlyIncome != null ? monthlyIncome : BigDecimal.ZERO,
            monthlyExpense != null ? monthlyExpense : BigDecimal.ZERO
        );
    }

    private BigDecimal computeAccountBalance(Long userId, Long accountId) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
            .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Account not found: " + accountId));
        BigDecimal income = transactionRepository.sumAmountByAccountIdAndType(accountId, TransactionType.INCOME);
        BigDecimal expense = transactionRepository.sumAmountByAccountIdAndType(accountId, TransactionType.EXPENSE);

        return account.getInitialBalance()
            .add(income != null ? income : BigDecimal.ZERO)
            .subtract(expense != null ? expense : BigDecimal.ZERO);
    }
}
