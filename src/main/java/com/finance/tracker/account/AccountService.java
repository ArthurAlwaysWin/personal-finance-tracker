package com.finance.tracker.account;

import com.finance.tracker.account.dto.AccountResponse;
import com.finance.tracker.account.dto.CreateAccountRequest;
import com.finance.tracker.account.dto.UpdateAccountRequest;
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

    @Transactional(readOnly = true)
    public Page<AccountResponse> findAll(boolean includeDeleted, Pageable pageable) {
        Page<Account> page;
        if (includeDeleted) {
            page = accountRepository.findAllIncludingDeleted(pageable);
        } else {
            page = accountRepository.findAll(pageable);
        }
        return page.map(AccountResponse::from);
    }

    @Transactional(readOnly = true)
    public AccountResponse findById(Long id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        return AccountResponse.from(account);
    }

    public AccountResponse create(CreateAccountRequest request) {
        BigDecimal initialBalance = request.initialBalance() != null
            ? request.initialBalance() : BigDecimal.ZERO;
        String currency = request.currency() != null ? request.currency() : "CNY";
        Account account = new Account(request.name(), request.accountType(), initialBalance, currency);
        account.setCurrency(currency);
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    public AccountResponse update(Long id, UpdateAccountRequest request) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        account.setName(request.name());
        account.setAccountType(request.accountType());
        account.setInitialBalance(request.initialBalance());
        account.setCurrency(request.currency());
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    public void softDelete(Long id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        account.softDelete();
        accountRepository.save(account);
    }

    public AccountResponse restore(Long id) {
        Account account = accountRepository.findByIdIncludingDeleted(id)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + id));
        account.restore();
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }
}
