package com.finance.tracker.category;

import com.finance.tracker.BaseIntegrationTest;
import com.finance.tracker.category.dto.CreateCategoryRequest;
import com.finance.tracker.category.dto.UpdateCategoryRequest;
import com.finance.tracker.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CategoryControllerTest extends BaseIntegrationTest {

    @Test
    void createCategory_ShouldReturn201() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);

        CreateCategoryRequest request = new CreateCategoryRequest(
            "Food", "Food", CategoryType.EXPENSE, "food-icon"
        );

        mockMvc.perform(post("/api/categories")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.nameEn").value("Food"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.icon").value("food-icon"));
    }

    @Test
    void createCategory_WithoutAuth_ShouldReturn401() throws Exception {
        CreateCategoryRequest request = new CreateCategoryRequest(
            "Food", "Food", CategoryType.EXPENSE, "food-icon"
        );

        int status = mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getStatus();

        assertTrue(status == 401 || status == 403,
            "Expected 401 or 403 but got " + status);
    }

    @Test
    void listCategories_ShouldReturnResults() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);

        createTestCategory(CategoryType.EXPENSE);

        mockMvc.perform(get("/api/categories")
                .header("Authorization", "Bearer " + token)
                .param("page", "0")
                .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    void listCategories_WithTypeFilter_ShouldReturnFilteredResults() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);

        mockMvc.perform(get("/api/categories")
                .header("Authorization", "Bearer " + token)
                .param("type", "INCOME")
                .param("page", "0")
                .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    void getCategory_WithValidId_ShouldReturnCategory() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);

        mockMvc.perform(get("/api/categories/" + category.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.getId()))
                .andExpect(jsonPath("$.name").value("Test Category"))
                .andExpect(jsonPath("$.type").value("EXPENSE"));
    }

    @Test
    void getCategory_WithNonExistentId_ShouldReturn404() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);

        mockMvc.perform(get("/api/categories/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCategory_ShouldReturnUpdatedCategory() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);

        UpdateCategoryRequest request = new UpdateCategoryRequest(
            "Updated Category", "Updated Category", "updated-icon"
        );

        mockMvc.perform(put("/api/categories/" + category.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Category"))
                .andExpect(jsonPath("$.nameEn").value("Updated Category"))
                .andExpect(jsonPath("$.icon").value("updated-icon"));
    }

    @Test
    void deleteCategory_ShouldPerformSoftDelete() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);

        mockMvc.perform(delete("/api/categories/" + category.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        Category deleted = categoryRepository.findById(category.getId()).orElse(null);
        assertNotNull(deleted);
        assertTrue(deleted.isDeleted());
        assertNotNull(deleted.getDeletedAt());
    }

    @Test
    void deleteDefaultCategory_ShouldReturn409() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);

        Category defaultCategory = new Category();
        defaultCategory.setName("Default");
        defaultCategory.setNameEn("Default");
        defaultCategory.setType(CategoryType.EXPENSE);
        defaultCategory.setIcon("default-icon");
        defaultCategory.setDefault(true);
        categoryRepository.save(defaultCategory);

        mockMvc.perform(delete("/api/categories/" + defaultCategory.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteCategory_WithNonExistentId_ShouldReturn404() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);

        mockMvc.perform(delete("/api/categories/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}