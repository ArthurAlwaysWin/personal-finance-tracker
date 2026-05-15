package com.finance.tracker.category;

import com.finance.tracker.category.dto.CategoryResponse;
import com.finance.tracker.category.dto.CreateCategoryRequest;
import com.finance.tracker.category.dto.UpdateCategoryRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Page<CategoryResponse> findAll(CategoryType type, boolean includeDeleted, Pageable pageable) {
        Page<Category> page;
        if (includeDeleted) {
            page = categoryRepository.findAllIncludingDeleted(pageable);
        } else if (type != null) {
            page = categoryRepository.findByType(type, pageable);
        } else {
            page = categoryRepository.findActive(pageable);
        }
        return page.map(CategoryResponse::from);
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findActiveById(id)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        return CategoryResponse.from(category);
    }

    public CategoryResponse create(CreateCategoryRequest request) {
        Category category = new Category(
            request.name(),
            request.nameEn(),
            request.type(),
            request.icon(),
            false
        );
        Category saved = categoryRepository.save(category);
        return CategoryResponse.from(saved);
    }

    public CategoryResponse update(Long id, UpdateCategoryRequest request) {
        Category category = categoryRepository.findActiveById(id)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        category.setName(request.name());
        category.setNameEn(request.nameEn());
        category.setIcon(request.icon());
        Category saved = categoryRepository.save(category);
        return CategoryResponse.from(saved);
    }

    public void softDelete(Long id) {
        Category category = categoryRepository.findActiveById(id)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        if (category.isDefault()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete default category");
        }
        category.softDelete();
        categoryRepository.save(category);
    }

    public CategoryResponse restore(Long id) {
        Category category = categoryRepository.findByIdIncludingDeleted(id)
            .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
        category.restore();
        Category saved = categoryRepository.save(category);
        return CategoryResponse.from(saved);
    }
}
