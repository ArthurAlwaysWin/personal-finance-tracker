package com.finance.tracker.transfer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request object for creating a transfer")
public record CreateTransferRequest(
    @Schema(description = "Source account ID", example = "1", required = true)
    @NotNull(message = "Source account ID is required")
    Long sourceAccountId,

    @Schema(description = "Destination account ID", example = "2", required = true)
    @NotNull(message = "Destination account ID is required")
    Long destinationAccountId,

    @Schema(description = "Transfer amount", example = "100.00", required = true)
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    BigDecimal amount,

    @Schema(description = "Transfer description", example = "Monthly savings transfer")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    String description
) {
    public CreateTransferRequest {
        if (sourceAccountId != null && destinationAccountId != null && sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
    }
}
