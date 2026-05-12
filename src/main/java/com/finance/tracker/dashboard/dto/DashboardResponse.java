package com.finance.tracker.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Map;

@Schema(description = "Dashboard response with multi-currency support")
public record DashboardResponse(
    @Schema(description = "Total balance in primary currency (AUD)", example = "15000.00")
    BigDecimal totalBalanceAUD,

    @Schema(description = "Balance breakdown by currency")
    Map<String, BigDecimal> balancesByCurrency,

    @Schema(description = "Number of accounts", example = "3")
    int accountCount,

    @Schema(description = "Total income for current month")
    BigDecimal monthlyIncome,

    @Schema(description = "Total expense for current month")
    BigDecimal monthlyExpense
) {}