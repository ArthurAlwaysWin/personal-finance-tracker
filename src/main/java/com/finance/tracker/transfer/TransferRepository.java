package com.finance.tracker.transfer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query("SELECT t FROM Transfer t WHERE t.user.id = :userId AND t.deletedAt IS NULL")
    Page<Transfer> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT t FROM Transfer t WHERE t.id = :id AND t.user.id = :userId AND t.deletedAt IS NULL")
    Optional<Transfer> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Query("SELECT t FROM Transfer t WHERE t.deletedAt IS NULL AND " +
           "(t.sourceAccount.id = :accountId OR t.destinationAccount.id = :accountId)")
    Page<Transfer> findByAccountId(@Param("accountId") Long accountId, Pageable pageable);
}
