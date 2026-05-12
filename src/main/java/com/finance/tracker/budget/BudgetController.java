package com.finance.tracker.budget;

import com.finance.tracker.auth.AuthPrincipal;
import com.finance.tracker.budget.dto.BudgetResponse;
import com.finance.tracker.budget.dto.CreateBudgetRequest;
import com.finance.tracker.budget.dto.UpdateBudgetRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Budgets", description = "Budget management endpoints")
@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @Operation(summary = "Create or update budget", description = "Creates or updates monthly budget limit for a category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Budget created/updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse createBudget(@AuthenticationPrincipal AuthPrincipal principal,
                                       @Valid @RequestBody CreateBudgetRequest request) {
        return budgetService.createOrUpdateBudget(principal.userId(), request);
    }

    @Operation(summary = "Get budget by ID", description = "Returns a single budget by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved budget"),
        @ApiResponse(responseCode = "404", description = "Budget not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping("/{id}")
    public BudgetResponse getBudget(@AuthenticationPrincipal AuthPrincipal principal,
                                    @PathVariable Long id) {
        return budgetService.getBudget(principal.userId(), id);
    }

    @Operation(summary = "List budgets for month", description = "Returns all budgets for a specific year-month")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved budgets"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @GetMapping
    public List<BudgetResponse> listBudgets(@AuthenticationPrincipal AuthPrincipal principal,
                                            @RequestParam String yearMonth) {
        return budgetService.listBudgets(principal.userId(), yearMonth);
    }

    @Operation(summary = "Update a budget", description = "Updates an existing budget by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Budget updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Budget not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @PutMapping("/{id}")
    public BudgetResponse updateBudget(@AuthenticationPrincipal AuthPrincipal principal,
                                       @PathVariable Long id,
                                       @Valid @RequestBody UpdateBudgetRequest request) {
        BudgetResponse existing = budgetService.getBudget(principal.userId(), id);
        CreateBudgetRequest upsertRequest = new CreateBudgetRequest(
            existing.categoryId(), existing.yearMonth(), request.amount());
        return budgetService.createOrUpdateBudget(principal.userId(), upsertRequest);
    }

    @Operation(summary = "Delete a budget", description = "Deletes a budget by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Budget deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Budget not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token required")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBudget(@AuthenticationPrincipal AuthPrincipal principal,
                             @PathVariable Long id) {
        budgetService.deleteBudget(principal.userId(), id);
    }
}
