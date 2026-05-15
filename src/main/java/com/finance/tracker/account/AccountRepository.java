package com.finance.tracker.account;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @Query("SELECT a FROM Account a WHERE a.id = :id")
    Optional<Account> findByIdIncludingDeleted(@Param("id") Long id);

    @Query("SELECT a FROM Account a")
    Page<Account> findAllIncludingDeleted(Pageable pageable);

    @Query("SELECT a FROM Account a WHERE a.user.id = :userId AND a.deletedAt IS NULL")
    Page<Account> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT a FROM Account a WHERE a.user.id = :userId")
    Page<Account> findAllByUserIdIncludingDeleted(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT a FROM Account a WHERE a.id = :id AND a.user.id = :userId AND a.deletedAt IS NULL")
    Optional<Account> findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
