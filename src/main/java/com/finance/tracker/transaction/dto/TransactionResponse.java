package com.finance.tracker.transaction.dto;

import com.finance.tracker.transaction.Transaction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Transaction response object")
public record TransactionResponse(
    @Schema(description = "Transaction ID", example = "1")
    Long id,

    @Schema(description = "Transaction type", example = "EXPENSE")
    String type,

    @Schema(description = "Transaction amount", example = "150.00")
    BigDecimal amount,

    @Schema(description = "Category ID", example = "1")
    Long categoryId,

    @Schema(description = "Category name", example = "Food")
    String categoryName,

    @Schema(description = "Account ID", example = "1")
    Long accountId,

    @Schema(description = "Account name", example = "Main Bank Card")
    String accountName,

    @Schema(description = "Transaction date", example = "2026-05-12")
    LocalDate date,

    @Schema(description = "Optional notes", example = "Grocery shopping")
    String notes,

    @Schema(description = "Highlighted notes with search matches", example = "Coffee at <mark>Starbucks</mark>")
    String highlightedNotes,

    @Schema(description = "Creation timestamp")
    LocalDateTime createdAt,

    @Schema(description = "Last update timestamp")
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
            null,
            tx.getCreatedAt(),
            tx.getUpdatedAt()
        );
    }

    public static TransactionResponse fromWithHighlight(Transaction tx, String highlightedNotes) {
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
            highlightedNotes,
            tx.getCreatedAt(),
            tx.getUpdatedAt()
        );
    }
}
