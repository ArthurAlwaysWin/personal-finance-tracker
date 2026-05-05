package com.finance.tracker.category;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Page<Category> findByType(CategoryType type, Pageable pageable);

    List<Category> findByIsDefaultTrue();

    @Query("SELECT c FROM Category c WHERE c.id = :id")
    Optional<Category> findByIdIncludingDeleted(@Param("id") Long id);

    @Query("SELECT c FROM Category c")
    Page<Category> findAllIncludingDeleted(Pageable pageable);
}
