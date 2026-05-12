package com.finance.tracker.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long>,
        JpaSpecificationExecutor<Transaction> {

    Page<Transaction> findByDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category JOIN FETCH t.account WHERE t.id = :id")
    Optional<Transaction> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category JOIN FETCH t.account WHERE t.date BETWEEN :from AND :to")
    Page<Transaction> findByDateBetweenWithDetails(@Param("from") LocalDate from,
                                                    @Param("to") LocalDate to,
                                                    Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.id = :id")
    Optional<Transaction> findByIdIncludingDeleted(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t")
    Page<Transaction> findAllIncludingDeleted(Pageable pageable);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category JOIN FETCH t.account WHERE t.id = :id AND t.user.id = :userId")
    Optional<Transaction> findByIdAndUserIdWithDetails(@Param("id") Long id, @Param("userId") Long userId);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user.id = :userId AND t.category.id = :categoryId " +
           "AND t.type = :type AND t.date BETWEEN :from AND :to")
    BigDecimal sumByUserAndCategoryAndTypeAndDateRange(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.account.id = :accountId AND t.type = :type AND t.deletedAt IS NULL")
    BigDecimal sumAmountByAccountIdAndType(@Param("accountId") Long accountId, @Param("type") TransactionType type);
}
