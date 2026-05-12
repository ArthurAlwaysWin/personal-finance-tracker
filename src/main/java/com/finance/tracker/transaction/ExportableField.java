package com.finance.tracker.transaction;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Fields that can be included in transaction exports")
public enum ExportableField {

    @Schema(description = "Transaction date")
    DATE("Date"),

    @Schema(description = "Transaction type (INCOME/EXPENSE)")
    TYPE("Type"),

    @Schema(description = "Transaction amount")
    AMOUNT("Amount"),

    @Schema(description = "Category name")
    CATEGORY("Category"),

    @Schema(description = "Account name")
    ACCOUNT("Account"),

    @Schema(description = "Transaction notes/description")
    DESCRIPTION("Description"),

    @Schema(description = "Additional notes")
    NOTES("Notes"),

    @Schema(description = "Creation timestamp")
    CREATED_AT("Created At");

    private final String displayName;

    ExportableField(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}