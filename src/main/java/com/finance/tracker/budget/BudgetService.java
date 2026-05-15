package com.finance.tracker.budget;

import com.finance.tracker.budget.dto.BudgetResponse;
import com.finance.tracker.budget.dto.CreateBudgetRequest;
import com.finance.tracker.budget.dto.UpdateBudgetRequest;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public BudgetResponse createOrUpdateBudget(Long userId, CreateBudgetRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
        Category category = categoryRepository.findActiveById(request.categoryId())
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + request.categoryId()));

        if (category.getType() != CategoryType.EXPENSE) {
            throw new IllegalArgumentException("Budgets can only be created for expense categories");
        }

        validateYearMonth(request.yearMonth());

        Budget budget = budgetRepository.findByUserIdAndCategoryIdAndYearMonth(
                userId, request.categoryId(), request.yearMonth())
            .map(existing -> {
                existing.setAmount(request.amount());
                return existing;
            })
            .orElseGet(() -> new Budget(user, category, request.yearMonth(), request.amount()));

        Budget saved = budgetRepository.save(budget);
        BigDecimal spent = calculateSpent(userId, request.categoryId(), request.yearMonth());
        return BudgetResponse.from(saved, spent);
    }

    @Transactional(readOnly = true)
    public BudgetResponse getBudget(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            .orElseThrow(() -> new EntityNotFoundException("Budget not found: " + budgetId));
        BigDecimal spent = calculateSpent(userId, budget.getCategory().getId(), budget.getYearMonth());
        return BudgetResponse.from(budget, spent);
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> listBudgets(Long userId, String yearMonth) {
        validateYearMonth(yearMonth);
        List<Budget> budgets = budgetRepository.findByUserIdAndYearMonth(userId, yearMonth);
        return budgets.stream()
            .map(budget -> {
                BigDecimal spent = calculateSpent(userId, budget.getCategory().getId(), budget.getYearMonth());
                return BudgetResponse.from(budget, spent);
            })
            .toList();
    }

    public void deleteBudget(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
            .orElseThrow(() -> new EntityNotFoundException("Budget not found: " + budgetId));
        budgetRepository.delete(budget);
    }

    private BigDecimal calculateSpent(Long userId, Long categoryId, String yearMonth) {
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();
        return transactionRepository.sumByUserAndCategoryAndTypeAndDateRange(
            userId, categoryId, TransactionType.EXPENSE, from, to);
    }

    private void validateYearMonth(String yearMonth) {
        try {
            YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid yearMonth format. Expected YYYY-MM");
        }
    }
}
