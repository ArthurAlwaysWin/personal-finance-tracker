package com.finance.tracker.transaction;

import com.finance.tracker.auth.AuthPrincipal;
import com.finance.tracker.transaction.dto.CreateTransactionRequest;
import com.finance.tracker.transaction.dto.TransactionResponse;
import com.finance.tracker.transaction.dto.UpdateTransactionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public Page<TransactionResponse> list(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "false") boolean includeDeleted,
            Pageable pageable) {
        return transactionService.findTransactions(principal.userId(), from, to, includeDeleted, pageable);
    }

    @GetMapping("/{id}")
    public TransactionResponse get(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        return transactionService.findById(principal.userId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@AuthenticationPrincipal AuthPrincipal principal,
                                      @Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.create(principal.userId(), request);
    }

    @PutMapping("/{id}")
    public TransactionResponse update(@AuthenticationPrincipal AuthPrincipal principal,
                                      @PathVariable Long id,
                                      @Valid @RequestBody UpdateTransactionRequest request) {
        return transactionService.update(principal.userId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        transactionService.softDelete(principal.userId(), id);
    }
}
