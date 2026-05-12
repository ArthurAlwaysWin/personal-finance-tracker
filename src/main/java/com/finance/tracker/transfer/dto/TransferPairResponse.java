package com.finance.tracker.transfer.dto;

import com.finance.tracker.transaction.dto.TransactionResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Transfer pair response with linked transactions")
public record TransferPairResponse(
    @Schema(description = "Transfer ID", example = "1")
    Long transferId,

    @Schema(description = "Transfer amount", example = "100.00")
    BigDecimal amount,

    @Schema(description = "Transfer date", example = "2026-05-13")
    LocalDate transferDate,

    @Schema(description = "Transfer description", example = "Monthly savings transfer")
    String description,

    @Schema(description = "Debit transaction details")
    TransactionResponse debitTransaction,

    @Schema(description = "Credit transaction details")
    TransactionResponse creditTransaction
) {}
