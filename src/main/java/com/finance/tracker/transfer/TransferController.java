package com.finance.tracker.transfer;

import com.finance.tracker.auth.AuthPrincipal;
import com.finance.tracker.transfer.dto.CreateTransferRequest;
import com.finance.tracker.transfer.dto.TransferPairResponse;
import com.finance.tracker.transfer.dto.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Transfers", description = "Account transfer endpoints")
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @Operation(summary = "Create a transfer", description = "Transfer funds between accounts")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Transfer created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse create(@AuthenticationPrincipal AuthPrincipal principal,
                                   @Valid @RequestBody CreateTransferRequest request) {
        return transferService.createTransfer(principal.userId(), request);
    }

    @Operation(summary = "List all transfers", description = "Returns all transfers for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved transfers"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping
    public Page<TransferResponse> list(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(required = false) Long accountId,
            Pageable pageable) {
        if (accountId != null) {
            return transferService.findByAccountId(principal.userId(), accountId, pageable);
        }
        return transferService.findTransfers(principal.userId(), pageable);
    }

    @Operation(summary = "Get transfer by ID", description = "Returns a single transfer by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved transfer"),
        @ApiResponse(responseCode = "404", description = "Transfer not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping("/{id}")
    public TransferResponse get(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        return transferService.findById(principal.userId(), id);
    }

    @Operation(summary = "Get transfer pair", description = "Returns linked debit and credit transaction details")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved transfer pair"),
        @ApiResponse(responseCode = "404", description = "Transfer not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping("/{id}/pair")
    public TransferPairResponse getPair(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable Long id) {
        return transferService.findTransferPair(principal.userId(), id);
    }
}
