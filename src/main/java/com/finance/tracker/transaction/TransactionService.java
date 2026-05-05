package com.finance.tracker.transaction;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.transaction.dto.CreateTransactionRequest;
import com.finance.tracker.transaction.dto.TransactionResponse;
import com.finance.tracker.transaction.dto.UpdateTransactionRequest;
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

    @Transactional(readOnly = true)
    public Page<TransactionResponse> findTransactions(
            LocalDate from, LocalDate to, boolean includeDeleted, Pageable pageable) {

        Specification<Transaction> spec = (root, query, cb) -> cb.conjunction();
        if (from != null) {
            spec = spec.and((root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("date"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("date"), to));
        }

        Page<Transaction> page;
        if (includeDeleted) {
            page = transactionRepository.findAllIncludingDeleted(pageable);
        } else {
            page = transactionRepository.findAll(spec, pageable);
        }
        return page.map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(Long id) {
        Transaction tx = transactionRepository.findByIdWithDetails(id)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
        return TransactionResponse.from(tx);
    }

    public TransactionResponse create(CreateTransactionRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId()));
        Account account = accountRepository.findById(request.accountId())
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + request.accountId()));

        Transaction tx = new Transaction(
            request.type(),
            request.amount(),
            request.date(),
            request.notes(),
            category,
            account
        );
        Transaction saved = transactionRepository.save(tx);
        return TransactionResponse.from(saved);
    }

    public TransactionResponse update(Long id, UpdateTransactionRequest request) {
        Transaction tx = transactionRepository.findByIdWithDetails(id)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));

        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId()));
        Account account = accountRepository.findById(request.accountId())
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + request.accountId()));

        tx.setAmount(request.amount());
        tx.setCategory(category);
        tx.setAccount(account);
        tx.setDate(request.date());
        tx.setNotes(request.notes());

        Transaction saved = transactionRepository.save(tx);
        return TransactionResponse.from(saved);
    }

    public void softDelete(Long id) {
        Transaction tx = transactionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
        tx.softDelete();
        transactionRepository.save(tx);
    }

    public TransactionResponse restore(Long id) {
        Transaction tx = transactionRepository.findByIdIncludingDeleted(id)
            .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
        tx.restore();
        Transaction saved = transactionRepository.save(tx);
        return TransactionResponse.from(saved);
    }
}
