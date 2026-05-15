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

    Page<Transaction> findByDateBetweenAndDeletedAtIsNull(LocalDate from, LocalDate to, Pageable pageable);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category JOIN FETCH t.account " +
           "WHERE t.id = :id AND t.deletedAt IS NULL")
    Optional<Transaction> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category JOIN FETCH t.account " +
           "WHERE t.date BETWEEN :from AND :to AND t.deletedAt IS NULL")
    Page<Transaction> findByDateBetweenWithDetails(@Param("from") LocalDate from,
                                                    @Param("to") LocalDate to,
                                                    Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.id = :id")
    Optional<Transaction> findByIdIncludingDeleted(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t")
    Page<Transaction> findAllIncludingDeleted(Pageable pageable);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.category JOIN FETCH t.account " +
           "WHERE t.id = :id AND t.user.id = :userId AND t.deletedAt IS NULL")
    Optional<Transaction> findByIdAndUserIdWithDetails(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT t FROM Transaction t WHERE t.id = :id AND t.user.id = :userId AND t.deletedAt IS NULL")
    Optional<Transaction> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user.id = :userId AND t.category.id = :categoryId " +
           "AND t.type = :type AND t.date BETWEEN :from AND :to AND t.deletedAt IS NULL")
    BigDecimal sumByUserAndCategoryAndTypeAndDateRange(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user.id = :userId AND t.type = :type AND t.date BETWEEN :from AND :to " +
           "AND t.deletedAt IS NULL AND t.transfer IS NULL")
    BigDecimal sumByUserAndTypeAndDateRangeExcludingTransfers(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.account.id = :accountId AND t.type = :type AND t.deletedAt IS NULL")
    BigDecimal sumAmountByAccountIdAndType(@Param("accountId") Long accountId, @Param("type") TransactionType type);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND " +
           "LOWER(t.notes) LIKE LOWER(CONCAT('%', :query, '%')) AND t.deletedAt IS NULL")
    Page<Transaction> searchByNotes(@Param("userId") Long userId, @Param("query") String query, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND " +
           "t.category.id = :categoryId AND t.deletedAt IS NULL")
    Page<Transaction> filterByCategory(@Param("userId") Long userId, @Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND " +
           "t.account.id = :accountId AND t.deletedAt IS NULL")
    Page<Transaction> filterByAccount(@Param("userId") Long userId, @Param("accountId") Long accountId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND " +
           "t.amount BETWEEN :minAmount AND :maxAmount AND t.deletedAt IS NULL")
    Page<Transaction> filterByAmountRange(@Param("userId") Long userId, @Param("minAmount") BigDecimal minAmount, @Param("maxAmount") BigDecimal maxAmount, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId AND " +
           "t.date BETWEEN :startDate AND :endDate AND t.deletedAt IS NULL")
    Page<Transaction> filterByDateRange(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);
}
