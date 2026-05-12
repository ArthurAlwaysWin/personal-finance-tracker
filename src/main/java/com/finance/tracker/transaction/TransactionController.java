package com.finance.tracker.transaction;

import com.finance.tracker.auth.AuthPrincipal;
import com.finance.tracker.transaction.dto.CreateTransactionRequest;
import com.finance.tracker.transaction.dto.TransactionExportRequest;
import com.finance.tracker.transaction.dto.TransactionResponse;
import com.finance.tracker.transaction.dto.TransactionSearchRequest;
import com.finance.tracker.transaction.dto.UpdateTransactionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Transactions", description = "Transaction management endpoints")
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionExportService transactionExportService;

    @Operation(summary = "List all transactions", description = "Returns transactions with optional date range filter")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved transactions"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping
    public Page<TransactionResponse> list(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "false") boolean includeDeleted,
            Pageable pageable) {
        return transactionService.findTransactions(principal.userId(), from, to, includeDeleted, pageable);
    }

    @Operation(summary = "Search and filter transactions", description = "Search transactions by text and filter by category, account, amount range, and date range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search results returned successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid search parameters"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping("/search")
    public Page<TransactionResponse> search(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid TransactionSearchRequest request) {
        return transactionService.searchTransactions(principal.userId(), request);
    }

    @Operation(summary = "Get transaction by ID", description = "Returns a single transaction by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved transaction"),
        @ApiResponse(responseCode = "404", description = "Transaction not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping("/{id}")
    public TransactionResponse get(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        return transactionService.findById(principal.userId(), id);
    }

    @Operation(summary = "Record a transaction", description = "Records an income or expense transaction")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Transaction recorded successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@AuthenticationPrincipal AuthPrincipal principal,
                                      @Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.create(principal.userId(), request);
    }

    @Operation(summary = "Update a transaction", description = "Updates an existing transaction by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transaction updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Transaction not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PutMapping("/{id}")
    public TransactionResponse update(@AuthenticationPrincipal AuthPrincipal principal,
                                      @PathVariable Long id,
                                      @Valid @RequestBody UpdateTransactionRequest request) {
        return transactionService.update(principal.userId(), id, request);
    }

    @Operation(summary = "Delete a transaction", description = "Soft deletes a transaction by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Transaction deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Transaction not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        transactionService.softDelete(principal.userId(), id);
    }

    @Operation(summary = "Export transactions", description = "Export transactions to CSV or JSON format with optional filters")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Export generated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid export parameters"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PostMapping("/export")
    public ResponseEntity<byte[]> export(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody TransactionExportRequest request) {
        
        byte[] data = transactionExportService.exportTransactions(principal.userId(), request);
        String filename = transactionExportService.generateFilename(request.format());
        
        MediaType contentType = "CSV".equals(request.format()) 
            ? MediaType.parseMediaType("text/csv; charset=UTF-8")
            : MediaType.APPLICATION_JSON;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(contentType);
        headers.setContentDispositionFormData("attachment", filename);
        headers.setContentLength(data.length);
        
        return new ResponseEntity<>(data, headers, HttpStatus.OK);
    }
}
