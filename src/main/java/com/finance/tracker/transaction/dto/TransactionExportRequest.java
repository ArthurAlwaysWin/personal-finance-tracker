package com.finance.tracker.transaction.dto;

import com.finance.tracker.transaction.ExportableField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Request object for exporting transactions")
public record TransactionExportRequest(
    @Schema(description = "Export format", example = "CSV", allowableValues = {"CSV", "JSON"})
    @NotNull(message = "Export format is required")
    String format,

    @Schema(description = "Start date filter (inclusive)", example = "2024-01-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate,

    @Schema(description = "End date filter (inclusive)", example = "2024-12-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate,

    @Schema(description = "Fields to include in export. If empty, all fields are exported.")
    Set<ExportableField> fields,

    @Schema(description = "Search text filter for notes")
    String query,

    @Schema(description = "Filter by category ID")
    Long categoryId,

    @Schema(description = "Filter by account ID")
    Long accountId,

    @Schema(description = "Minimum amount filter")
    java.math.BigDecimal minAmount,

    @Schema(description = "Maximum amount filter")
    java.math.BigDecimal maxAmount
) {
    public TransactionExportRequest {
        if (format != null) {
            format = format.toUpperCase();
        }
    }
}