package com.finance.tracker.account.dto;

import com.finance.tracker.account.Account;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Account response object")
public record AccountResponse(
    @Schema(description = "Account ID", example = "1")
    Long id,

    @Schema(description = "Account name", example = "Main Bank Card")
    String name,

    @Schema(description = "Account type", example = "BANK_CARD")
    String accountType,

    @Schema(description = "Initial balance", example = "1000.00")
    BigDecimal initialBalance,

    @Schema(description = "Currency code", example = "CNY")
    String currency,

    @Schema(description = "Whether account is deleted", example = "false")
    boolean deleted,

    @Schema(description = "Creation timestamp")
    LocalDateTime createdAt,

    @Schema(description = "Last update timestamp")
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
