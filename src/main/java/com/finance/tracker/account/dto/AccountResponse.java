package com.finance.tracker.account.dto;

import com.finance.tracker.account.Account;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
    Long id,
    String name,
    String accountType,
    BigDecimal initialBalance,
    String currency,
    boolean deleted,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
            account.getId(),
            account.getName(),
            account.getAccountType().name(),
            account.getInitialBalance(),
            account.getCurrency(),
            account.isDeleted(),
            account.getCreatedAt(),
            account.getUpdatedAt()
        );
    }
}
