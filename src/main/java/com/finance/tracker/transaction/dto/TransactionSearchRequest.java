package com.finance.tracker.transaction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Request object for searching and filtering transactions")
public record TransactionSearchRequest(
    @Schema(description = "Search text for description and notes", example = "coffee")
    String query,

    @Schema(description = "Filter by category ID", example = "1")
    Long categoryId,

    @Schema(description = "Filter by account ID", example = "1")
    Long accountId,

    @Schema(description = "Minimum amount filter", example = "5.00")
    BigDecimal minAmount,

    @Schema(description = "Maximum amount filter", example = "50.00")
    BigDecimal maxAmount,

    @Schema(description = "Start date filter (inclusive)", example = "2024-01-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate,

    @Schema(description = "End date filter (inclusive)", example = "2024-12-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate,

    @Schema(description = "Page number (0-indexed)", example = "0")
    @Min(value = 0, message = "page must be >= 0")
    int page,

    @Schema(description = "Page size", example = "20")
    @Min(value = 1, message = "size must be >= 1")
    @Max(value = 100, message = "size must be <= 100")
    int size,

    @Schema(description = "Sort field", example = "date")
    String sortBy,

    @Schema(description = "Sort direction", example = "DESC")
    String sortDirection
) {
    public TransactionSearchRequest {
        if (page < 0) page = 0;
        if (size < 1) size = 20;
        if (size > 100) size = 100;
        if (sortBy == null || sortBy.isBlank()) sortBy = "date";
        if (sortDirection == null || sortDirection.isBlank()) sortDirection = "DESC";
    }
}
