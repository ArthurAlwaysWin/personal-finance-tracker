package com.finance.tracker.category;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("SELECT c FROM Category c WHERE c.type = :type AND c.deletedAt IS NULL")
    Page<Category> findByType(@Param("type") CategoryType type, Pageable pageable);

    @Query("SELECT c FROM Category c WHERE c.deletedAt IS NULL")
    Page<Category> findActive(Pageable pageable);

    @Query("SELECT c FROM Category c WHERE c.id = :id AND c.deletedAt IS NULL")
    Optional<Category> findActiveById(@Param("id") Long id);

    @Query("SELECT c FROM Category c WHERE c.name = :name AND c.type = :type AND c.deletedAt IS NULL")
    Optional<Category> findActiveByNameAndType(@Param("name") String name, @Param("type") CategoryType type);

    @Query("SELECT c FROM Category c WHERE c.isDefault = true AND c.deletedAt IS NULL")
    List<Category> findByIsDefaultTrue();

    @Query("SELECT c FROM Category c WHERE c.id = :id")
    Optional<Category> findByIdIncludingDeleted(@Param("id") Long id);

    @Query("SELECT c FROM Category c")
    Page<Category> findAllIncludingDeleted(Pageable pageable);
}
