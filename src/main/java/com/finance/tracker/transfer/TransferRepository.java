package com.finance.tracker.transfer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Page<Transfer> findByUserId(Long userId, Pageable pageable);

    Optional<Transfer> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT t FROM Transfer t WHERE t.sourceAccount.id = :accountId OR t.destinationAccount.id = :accountId")
    Page<Transfer> findByAccountId(@Param("accountId") Long accountId, Pageable pageable);
}
