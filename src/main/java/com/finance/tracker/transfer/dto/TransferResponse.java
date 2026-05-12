package com.finance.tracker.transfer.dto;

import com.finance.tracker.transfer.Transfer;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Transfer response object")
public record TransferResponse(
    @Schema(description = "Transfer ID", example = "1")
    Long id,

    @Schema(description = "Source account ID", example = "1")
    Long sourceAccountId,

    @Schema(description = "Source account name", example = "Main Bank Card")
    String sourceAccountName,

    @Schema(description = "Destination account ID", example = "2")
    Long destinationAccountId,

    @Schema(description = "Destination account name", example = "Savings Account")
    String destinationAccountName,

    @Schema(description = "Transfer amount", example = "100.00")
    BigDecimal amount,

    @Schema(description = "Transfer description", example = "Monthly savings transfer")
    String description,

    @Schema(description = "Transfer date", example = "2026-05-13")
    LocalDate transferDate,

    @Schema(description = "Debit transaction ID", example = "1")
    Long debitTransactionId,

    @Schema(description = "Credit transaction ID", example = "2")
    Long creditTransactionId,

    @Schema(description = "Soft delete flag", example = "false")
    boolean deleted,

    @Schema(description = "Creation timestamp")
    LocalDateTime createdAt,

    @Schema(description = "Last update timestamp")
    LocalDateTime updatedAt
) {
    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
            transfer.getId(),
            transfer.getSourceAccount().getId(),
            transfer.getSourceAccount().getName(),
            transfer.getDestinationAccount().getId(),
            transfer.getDestinationAccount().getName(),
            transfer.getAmount(),
            transfer.getDescription(),
            transfer.getTransferDate(),
            transfer.getDebitTransaction().getId(),
            transfer.getCreditTransaction().getId(),
            transfer.isDeleted(),
            transfer.getCreatedAt(),
            transfer.getUpdatedAt()
        );
    }
}
