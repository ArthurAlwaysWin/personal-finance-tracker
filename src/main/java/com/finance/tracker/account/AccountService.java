package com.finance.tracker.account;

import com.finance.tracker.account.dto.AccountResponse;
import com.finance.tracker.account.dto.CreateAccountRequest;
import com.finance.tracker.account.dto.UpdateAccountRequest;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public Page<AccountResponse> findAll(Long userId, boolean includeDeleted, Pageable pageable) {
        Page<Account> page;
        if (includeDeleted) {
            page = accountRepository.findAllByUserIdIncludingDeleted(userId, pageable);
        } else {
            page = accountRepository.findByUserId(userId, pageable);
        }
        return page.map(AccountResponse::from);
    }

    @Transactional(readOnly = true)
    public AccountResponse findById(Long userId, Long id) {
        Account account = accountRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        return AccountResponse.from(account);
    }

    public AccountResponse create(Long userId, CreateAccountRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        BigDecimal initialBalance = request.initialBalance() != null
            ? request.initialBalance() : BigDecimal.ZERO;
        String currency = request.currency() != null ? request.currency() : "CNY";
        Account account = new Account(request.name(), request.accountType(), initialBalance, currency);
        account.setCurrency(currency);
        account.setUser(user);
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    public AccountResponse update(Long userId, Long id, UpdateAccountRequest request) {
        Account account = accountRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        account.setName(request.name());
        account.setAccountType(request.accountType());
        account.setInitialBalance(request.initialBalance());
        account.setCurrency(request.currency());
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    public void softDelete(Long userId, Long id) {
        Account account = accountRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        account.softDelete();
        accountRepository.save(account);
    }

    public AccountResponse restore(Long userId, Long id) {
        Account account = accountRepository.findByIdIncludingDeleted(id)
            .filter(a -> a.getUser() != null && a.getUser().getId().equals(userId))
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        account.restore();
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public BigDecimal computeBalance(Long userId, Long accountId) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + accountId));

        BigDecimal income = transactionRepository.sumAmountByAccountIdAndType(accountId, TransactionType.INCOME);
        BigDecimal expense = transactionRepository.sumAmountByAccountIdAndType(accountId, TransactionType.EXPENSE);

        return account.getInitialBalance()
            .add(income != null ? income : BigDecimal.ZERO)
            .subtract(expense != null ? expense : BigDecimal.ZERO);
    }
}
