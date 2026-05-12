package com.finance.tracker.budget;

import com.finance.tracker.BaseIntegrationTest;
import com.finance.tracker.budget.dto.CreateBudgetRequest;
import com.finance.tracker.budget.dto.UpdateBudgetRequest;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BudgetControllerTest extends BaseIntegrationTest {

    @Test
    void createBudget_ShouldReturn201() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        
        CreateBudgetRequest request = new CreateBudgetRequest(
            category.getId(), "2026-05", new BigDecimal("1000.00")
        );
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(category.getId()))
                .andExpect(jsonPath("$.yearMonth").value("2026-05"))
                .andExpect(jsonPath("$.amount").value(1000.00))
                .andExpect(jsonPath("$.spent").value(0))
                .andExpect(jsonPath("$.remaining").value(1000.00))
                .andExpect(jsonPath("$.progressPercentage").value(0.0))
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
        assertTrue(response.contains("1000.00"));
        assertTrue(response.contains("2026-05"));
    }

    @Test
    void createBudget_WithIncomeCategory_ShouldReturn4xxOr5xx() throws Exception {
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.INCOME);

        CreateBudgetRequest request = new CreateBudgetRequest(
            category.getId(), "2026-05", new BigDecimal("1000.00")
        );

        int status = mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getStatus();

        assertTrue(status >= 400, "Expected error status but got " + status);
    }

    @Test
    void createBudget_WithoutAuth_ShouldReturn401() throws Exception {
        CreateBudgetRequest request = new CreateBudgetRequest(
            1L, "2026-05", new BigDecimal("1000.00")
        );

        int status = mockMvc.perform(post("/api/budgets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getStatus();

        assertTrue(status == 401 || status == 403,
            "Expected 401 or 403 but got " + status);
    }

    @Test
    void getBudget_WithValidId_ShouldReturnBudget() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        
        CreateBudgetRequest createRequest = new CreateBudgetRequest(
            category.getId(), "2026-05", new BigDecimal("1000.00")
        );
        
        MvcResult createResult = mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String createResponse = createResult.getResponse().getContentAsString();
        Long budgetId = objectMapper.readTree(createResponse).get("id").asLong();
        
        // Act & Assert
        mockMvc.perform(get("/api/budgets/" + budgetId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(budgetId))
                .andExpect(jsonPath("$.categoryId").value(category.getId()))
                .andExpect(jsonPath("$.yearMonth").value("2026-05"))
                .andExpect(jsonPath("$.amount").value(1000.00));
    }

    @Test
    void getBudget_WithNonExistentId_ShouldReturn404() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/budgets/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void listBudgets_ShouldReturnListOfBudgets() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category1 = createTestCategory(CategoryType.EXPENSE);
        Category category2 = createTestCategory(CategoryType.EXPENSE);
        
        CreateBudgetRequest request1 = new CreateBudgetRequest(
            category1.getId(), "2026-05", new BigDecimal("1000.00")
        );
        CreateBudgetRequest request2 = new CreateBudgetRequest(
            category2.getId(), "2026-05", new BigDecimal("500.00")
        );
        
        mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());
        
        mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isCreated());
        
        // Act & Assert
        mockMvc.perform(get("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .param("yearMonth", "2026-05"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateBudget_ShouldReturnUpdatedBudget() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        
        CreateBudgetRequest createRequest = new CreateBudgetRequest(
            category.getId(), "2026-05", new BigDecimal("1000.00")
        );
        
        MvcResult createResult = mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String createResponse = createResult.getResponse().getContentAsString();
        Long budgetId = objectMapper.readTree(createResponse).get("id").asLong();
        
        UpdateBudgetRequest updateRequest = new UpdateBudgetRequest(
            new BigDecimal("1500.00")
        );
        
        // Act & Assert
        mockMvc.perform(put("/api/budgets/" + budgetId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1500.00));
    }

    @Test
    void deleteBudget_ShouldReturn204() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        
        CreateBudgetRequest createRequest = new CreateBudgetRequest(
            category.getId(), "2026-05", new BigDecimal("1000.00")
        );
        
        MvcResult createResult = mockMvc.perform(post("/api/budgets")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        String createResponse = createResult.getResponse().getContentAsString();
        Long budgetId = objectMapper.readTree(createResponse).get("id").asLong();
        
        // Act & Assert
        mockMvc.perform(delete("/api/budgets/" + budgetId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        
        // Verify budget is deleted
        mockMvc.perform(get("/api/budgets/" + budgetId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBudget_WithNonExistentId_ShouldReturn404() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(delete("/api/budgets/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}