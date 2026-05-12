package com.finance.tracker.budget;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserIdAndYearMonth(Long userId, String yearMonth);

    Optional<Budget> findByUserIdAndCategoryIdAndYearMonth(Long userId, Long categoryId, String yearMonth);

    boolean existsByUserIdAndCategoryIdAndYearMonth(Long userId, Long categoryId, String yearMonth);

    Optional<Budget> findByIdAndUserId(Long id, Long userId);
}
