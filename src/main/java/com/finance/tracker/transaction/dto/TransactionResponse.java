package com.finance.tracker.transaction.dto;

import com.finance.tracker.transaction.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionResponse(
    Long id,
    String type,
    BigDecimal amount,
    Long categoryId,
    String categoryName,
    Long accountId,
    String accountName,
    LocalDate date,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static TransactionResponse from(Transaction tx) {
        return new TransactionResponse(
            tx.getId(),
            tx.getType().name(),
            tx.getAmount(),
            tx.getCategory().getId(),
            tx.getCategory().getName(),
            tx.getAccount().getId(),
            tx.getAccount().getName(),
            tx.getDate(),
            tx.getNotes(),
            tx.getCreatedAt(),
            tx.getUpdatedAt()
        );
    }
}
