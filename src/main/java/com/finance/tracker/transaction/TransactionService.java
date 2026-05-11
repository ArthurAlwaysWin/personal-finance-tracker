package com.finance.tracker.transaction;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.transaction.dto.CreateTransactionRequest;
import com.finance.tracker.transaction.dto.TransactionResponse;
import com.finance.tracker.transaction.dto.UpdateTransactionRequest;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<TransactionResponse> findTransactions(
            Long userId, LocalDate from, LocalDate to, boolean includeDeleted, Pageable pageable) {

        Specification<Transaction> spec = (root, query, cb) ->
                cb.equal(root.get("user").get("id"), userId);
        if (from != null) {
            spec = spec.and((root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("date"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("date"), to));
        }
        if (includeDeleted) {
            spec = spec.and((root, query, cb) ->
                cb.conjunction());
        }

        Page<Transaction> page = transactionRepository.findAll(spec, pageable);
        return page.map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(Long userId, Long id) {
        Transaction tx = transactionRepository.findByIdAndUserIdWithDetails(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
        return TransactionResponse.from(tx);
    }

    public TransactionResponse create(Long userId, CreateTransactionRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId()));
        Account account = accountRepository.findByIdAndUserId(request.accountId(), userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + request.accountId()));

        Transaction tx = new Transaction(
            request.type(),
            request.amount(),
            request.date(),
            request.notes(),
            category,
            account
        );
        tx.setUser(user);
        Transaction saved = transactionRepository.save(tx);
        return TransactionResponse.from(saved);
    }

    public TransactionResponse update(Long userId, Long id, UpdateTransactionRequest request) {
        Transaction tx = transactionRepository.findByIdAndUserIdWithDetails(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));

        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId()));
        Account account = accountRepository.findByIdAndUserId(request.accountId(), userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + request.accountId()));

        tx.setAmount(request.amount());
        tx.setCategory(category);
        tx.setAccount(account);
        tx.setDate(request.date());
        tx.setNotes(request.notes());

        Transaction saved = transactionRepository.save(tx);
        return TransactionResponse.from(saved);
    }

    public void softDelete(Long userId, Long id) {
        Transaction tx = transactionRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
        tx.softDelete();
        transactionRepository.save(tx);
    }

    public TransactionResponse restore(Long userId, Long id) {
        Transaction tx = transactionRepository.findByIdIncludingDeleted(id)
            .filter(t -> t.getUser() != null && t.getUser().getId().equals(userId))
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
        tx.restore();
        Transaction saved = transactionRepository.save(tx);
        return TransactionResponse.from(saved);
    }
}
