package com.finance.tracker.budget;

import com.finance.tracker.auth.AuthPrincipal;
import com.finance.tracker.budget.dto.BudgetResponse;
import com.finance.tracker.budget.dto.CreateBudgetRequest;
import com.finance.tracker.budget.dto.UpdateBudgetRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetResponse createBudget(@AuthenticationPrincipal AuthPrincipal principal,
                                       @Valid @RequestBody CreateBudgetRequest request) {
        return budgetService.createOrUpdateBudget(principal.userId(), request);
    }

    @GetMapping("/{id}")
    public BudgetResponse getBudget(@AuthenticationPrincipal AuthPrincipal principal,
                                    @PathVariable Long id) {
        return budgetService.getBudget(principal.userId(), id);
    }

    @GetMapping
    public List<BudgetResponse> listBudgets(@AuthenticationPrincipal AuthPrincipal principal,
                                            @RequestParam String yearMonth) {
        return budgetService.listBudgets(principal.userId(), yearMonth);
    }

    @PutMapping("/{id}")
    public BudgetResponse updateBudget(@AuthenticationPrincipal AuthPrincipal principal,
                                       @PathVariable Long id,
                                       @Valid @RequestBody UpdateBudgetRequest request) {
        BudgetResponse existing = budgetService.getBudget(principal.userId(), id);
        CreateBudgetRequest upsertRequest = new CreateBudgetRequest(
            existing.categoryId(), existing.yearMonth(), request.amount());
        return budgetService.createOrUpdateBudget(principal.userId(), upsertRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBudget(@AuthenticationPrincipal AuthPrincipal principal,
                             @PathVariable Long id) {
        budgetService.deleteBudget(principal.userId(), id);
    }
}
