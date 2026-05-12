package com.finance.tracker.exchange;

import com.finance.tracker.auth.AuthPrincipal;
import com.finance.tracker.exchange.dto.CreateExchangeRateRequest;
import com.finance.tracker.exchange.dto.CurrencyConversionResponse;
import com.finance.tracker.exchange.dto.ExchangeRateResponse;
import com.finance.tracker.exchange.dto.UpdateExchangeRateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Exchange Rates", description = "Currency exchange rate management endpoints")
@RestController
@RequestMapping("/api/exchange-rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    @Operation(summary = "Create exchange rate", description = "Creates a new exchange rate for currency conversion")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Exchange rate created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExchangeRateResponse create(@AuthenticationPrincipal AuthPrincipal principal,
                                       @Valid @RequestBody CreateExchangeRateRequest request) {
        return exchangeRateService.create(principal.userId(), request);
    }

    @Operation(summary = "Update exchange rate", description = "Updates an existing exchange rate")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Exchange rate updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Exchange rate not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PutMapping("/{id}")
    public ExchangeRateResponse update(@AuthenticationPrincipal AuthPrincipal principal,
                                       @PathVariable Long id,
                                       @Valid @RequestBody UpdateExchangeRateRequest request) {
        return exchangeRateService.update(principal.userId(), id, request);
    }

    @Operation(summary = "List exchange rates", description = "Returns all active exchange rates for the user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved exchange rates"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping
    public List<ExchangeRateResponse> list(@AuthenticationPrincipal AuthPrincipal principal) {
        return exchangeRateService.findAll(principal.userId());
    }

    @Operation(summary = "Convert currency", description = "Converts an amount between currencies using configured exchange rates")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conversion successful"),
        @ApiResponse(responseCode = "400", description = "Invalid parameters"),
        @ApiResponse(responseCode = "404", description = "No exchange rate found for conversion"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping("/convert")
    public CurrencyConversionResponse convert(@AuthenticationPrincipal AuthPrincipal principal,
                                              @RequestParam String fromCurrency,
                                              @RequestParam String toCurrency,
                                              @RequestParam BigDecimal amount) {
        return exchangeRateService.convert(principal.userId(), fromCurrency, toCurrency, amount);
    }
}