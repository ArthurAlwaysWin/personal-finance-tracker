package com.finance.tracker.budget;

import com.finance.tracker.budget.dto.BudgetResponse;
import com.finance.tracker.budget.dto.CreateBudgetRequest;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private BudgetService budgetService;

    private YearMonth parseYearMonth(String yearMonth) {
        return YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    @Test
    void createOrUpdateBudget_WithNewBudget_ShouldCreateBudget() {
        Long userId = 1L;
        Long categoryId = 1L;
        String yearMonth = "2026-05";
        BigDecimal amount = new BigDecimal("1000.00");
        BigDecimal spent = new BigDecimal("250.00");

        User user = new User();
        user.setUsername("testuser");

        Category category = new Category();
        category.setName("Food");
        category.setType(CategoryType.EXPENSE);

        Budget budget = new Budget();
        budget.setUser(user);
        budget.setCategory(category);
        budget.setYearMonth(yearMonth);
        budget.setAmount(amount);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(categoryId)).thenReturn(Optional.of(category));
        when(budgetRepository.findByUserIdAndCategoryIdAndYearMonth(userId, categoryId, yearMonth))
            .thenReturn(Optional.empty());
        when(budgetRepository.save(any(Budget.class))).thenReturn(budget);

        YearMonth ym = parseYearMonth(yearMonth);
        when(transactionRepository.sumByUserAndCategoryAndTypeAndDateRange(
            eq(userId), any(), eq(TransactionType.EXPENSE), eq(ym.atDay(1)), eq(ym.atEndOfMonth())))
            .thenReturn(spent);

        CreateBudgetRequest request = new CreateBudgetRequest(categoryId, yearMonth, amount);

        BudgetResponse result = budgetService.createOrUpdateBudget(userId, request);

        assertNotNull(result);
        assertEquals(amount, result.amount());
        assertEquals(spent, result.spent());
        assertEquals(new BigDecimal("750.00"), result.remaining());
        assertEquals(25.0, result.progressPercentage());
        verify(budgetRepository).save(any(Budget.class));
    }

    @Test
    void createOrUpdateBudget_WithExistingBudget_ShouldUpdateBudget() {
        Long userId = 1L;
        Long categoryId = 1L;
        String yearMonth = "2026-05";
        BigDecimal oldAmount = new BigDecimal("500.00");
        BigDecimal newAmount = new BigDecimal("1000.00");
        BigDecimal spent = new BigDecimal("200.00");

        User user = new User();
        user.setUsername("testuser");

        Category category = new Category();
        category.setName("Food");
        category.setType(CategoryType.EXPENSE);

        Budget existingBudget = new Budget();
        existingBudget.setUser(user);
        existingBudget.setCategory(category);
        existingBudget.setYearMonth(yearMonth);
        existingBudget.setAmount(oldAmount);

        Budget updatedBudget = new Budget();
        updatedBudget.setUser(user);
        updatedBudget.setCategory(category);
        updatedBudget.setYearMonth(yearMonth);
        updatedBudget.setAmount(newAmount);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(categoryId)).thenReturn(Optional.of(category));
        when(budgetRepository.findByUserIdAndCategoryIdAndYearMonth(userId, categoryId, yearMonth))
            .thenReturn(Optional.of(existingBudget));
        when(budgetRepository.save(any(Budget.class))).thenReturn(updatedBudget);

        YearMonth ym = parseYearMonth(yearMonth);
        when(transactionRepository.sumByUserAndCategoryAndTypeAndDateRange(
            eq(userId), any(), eq(TransactionType.EXPENSE), eq(ym.atDay(1)), eq(ym.atEndOfMonth())))
            .thenReturn(spent);

        CreateBudgetRequest request = new CreateBudgetRequest(categoryId, yearMonth, newAmount);

        BudgetResponse result = budgetService.createOrUpdateBudget(userId, request);

        assertNotNull(result);
        assertEquals(newAmount, result.amount());
        assertEquals(spent, result.spent());
        assertEquals(new BigDecimal("800.00"), result.remaining());
        assertEquals(20.0, result.progressPercentage());
        verify(budgetRepository).save(any(Budget.class));
    }

    @Test
    void createOrUpdateBudget_WithIncomeCategory_ShouldThrowException() {
        Long userId = 1L;
        Long categoryId = 1L;
        String yearMonth = "2026-05";
        BigDecimal amount = new BigDecimal("1000.00");

        User user = new User();
        user.setUsername("testuser");

        Category category = new Category();
        category.setName("Salary");
        category.setType(CategoryType.INCOME);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(categoryId)).thenReturn(Optional.of(category));

        CreateBudgetRequest request = new CreateBudgetRequest(categoryId, yearMonth, amount);

        assertThrows(IllegalArgumentException.class, () -> {
            budgetService.createOrUpdateBudget(userId, request);
        });

        verify(budgetRepository, never()).save(any());
    }

    @Test
    void getBudget_WithValidId_ShouldReturnBudget() {
        Long userId = 1L;
        Long budgetId = 1L;
        String yearMonth = "2026-05";
        BigDecimal amount = new BigDecimal("1000.00");
        BigDecimal spent = new BigDecimal("750.00");

        User user = new User();
        user.setUsername("testuser");

        Category category = new Category();
        category.setName("Food");
        category.setType(CategoryType.EXPENSE);

        Budget budget = new Budget();
        budget.setUser(user);
        budget.setCategory(category);
        budget.setYearMonth(yearMonth);
        budget.setAmount(amount);

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(budget));

        YearMonth ym = parseYearMonth(yearMonth);
        when(transactionRepository.sumByUserAndCategoryAndTypeAndDateRange(
            eq(userId), any(), eq(TransactionType.EXPENSE), eq(ym.atDay(1)), eq(ym.atEndOfMonth())))
            .thenReturn(spent);

        BudgetResponse result = budgetService.getBudget(userId, budgetId);

        assertNotNull(result);
        assertEquals(amount, result.amount());
        assertEquals(spent, result.spent());
        assertEquals(new BigDecimal("250.00"), result.remaining());
        assertEquals(75.0, result.progressPercentage());
        verify(budgetRepository).findByIdAndUserId(budgetId, userId);
    }

    @Test
    void getBudget_WithNonExistentId_ShouldThrowException() {
        Long userId = 1L;
        Long budgetId = 999L;

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> {
            budgetService.getBudget(userId, budgetId);
        });

        verify(budgetRepository).findByIdAndUserId(budgetId, userId);
    }

    @Test
    void listBudgets_ShouldReturnListOfBudgets() {
        Long userId = 1L;
        String yearMonth = "2026-05";
        BigDecimal amount1 = new BigDecimal("1000.00");
        BigDecimal amount2 = new BigDecimal("500.00");
        BigDecimal spent1 = new BigDecimal("300.00");
        BigDecimal spent2 = new BigDecimal("100.00");

        User user = new User();
        user.setUsername("testuser");

        Category category1 = new Category();
        category1.setName("Food");
        category1.setType(CategoryType.EXPENSE);

        Category category2 = new Category();
        category2.setName("Transport");
        category2.setType(CategoryType.EXPENSE);

        Budget budget1 = new Budget();
        budget1.setUser(user);
        budget1.setCategory(category1);
        budget1.setYearMonth(yearMonth);
        budget1.setAmount(amount1);

        Budget budget2 = new Budget();
        budget2.setUser(user);
        budget2.setCategory(category2);
        budget2.setYearMonth(yearMonth);
        budget2.setAmount(amount2);

        List<Budget> budgets = Arrays.asList(budget1, budget2);

        when(budgetRepository.findByUserIdAndYearMonth(userId, yearMonth)).thenReturn(budgets);

        YearMonth ym = parseYearMonth(yearMonth);
        when(transactionRepository.sumByUserAndCategoryAndTypeAndDateRange(
            eq(userId), any(), eq(TransactionType.EXPENSE), eq(ym.atDay(1)), eq(ym.atEndOfMonth())))
            .thenReturn(spent1)
            .thenReturn(spent2);

        List<BudgetResponse> result = budgetService.listBudgets(userId, yearMonth);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(amount1, result.get(0).amount());
        assertEquals(spent1, result.get(0).spent());
        assertEquals(amount2, result.get(1).amount());
        assertEquals(spent2, result.get(1).spent());
        verify(budgetRepository).findByUserIdAndYearMonth(userId, yearMonth);
    }

    @Test
    void deleteBudget_WithValidId_ShouldDeleteBudget() {
        Long userId = 1L;
        Long budgetId = 1L;

        User user = new User();
        user.setUsername("testuser");

        Budget budget = new Budget();
        budget.setUser(user);

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(budget));

        budgetService.deleteBudget(userId, budgetId);

        verify(budgetRepository).delete(budget);
    }

    @Test
    void deleteBudget_WithNonExistentId_ShouldThrowException() {
        Long userId = 1L;
        Long budgetId = 999L;

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> {
            budgetService.deleteBudget(userId, budgetId);
        });

        verify(budgetRepository, never()).delete(any());
    }
}
