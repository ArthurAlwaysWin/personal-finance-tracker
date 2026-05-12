package com.finance.tracker.transaction;

import com.finance.tracker.BaseIntegrationTest;
import com.finance.tracker.account.Account;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.transaction.dto.CreateTransactionRequest;
import com.finance.tracker.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionControllerTest extends BaseIntegrationTest {

    @Test
    void createExpenseTransaction_ShouldReturn201() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        Account account = createTestAccount(user);
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE, new BigDecimal("150.00"), category.getId(),
            account.getId(), LocalDate.now(), "Grocery shopping"
        );
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(150.00))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.categoryName").exists())
                .andExpect(jsonPath("$.accountName").exists())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
        assertTrue(response.contains("150.00"));
        assertTrue(response.contains("EXPENSE"));
    }

    @Test
    void createIncomeTransaction_ShouldReturn201() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.INCOME);
        Account account = createTestAccount(user);
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.INCOME, new BigDecimal("5000.00"), category.getId(),
            account.getId(), LocalDate.now(), "May salary"
        );
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(5000.00))
                .andExpect(jsonPath("$.type").value("INCOME"))
                .andExpect(jsonPath("$.categoryName").exists())
                .andExpect(jsonPath("$.accountName").exists())
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
        assertTrue(response.contains("5000.00"));
        assertTrue(response.contains("INCOME"));
    }

    @Test
    void createTransaction_WithoutAuth_ShouldReturn401() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE, new BigDecimal("100.00"), 1L,
            1L, LocalDate.now(), "Test"
        );

        int status = mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getStatus();

        assertTrue(status == 401 || status == 403,
            "Expected 401 or 403 but got " + status);
    }

    @Test
    void listTransactions_ShouldReturnPaginatedResults() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        Account account = createTestAccount(user);
        
        // Create 15 transactions
        for (int i = 1; i <= 15; i++) {
            createTestTransaction(user, account, category, TransactionType.EXPENSE, 
                new BigDecimal(String.valueOf(i * 100)));
        }
        
        // Act & Assert
        mockMvc.perform(get("/api/transactions")
                .header("Authorization", "Bearer " + token)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(15));
    }

    @Test
    void listTransactions_WithDateFilter_ShouldReturnFilteredResults() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        Account account = createTestAccount(user);
        
        // Create transactions for different dates
        createTestTransaction(user, account, category, TransactionType.EXPENSE, 
            new BigDecimal("100.00"));
        createTestTransaction(user, account, category, TransactionType.EXPENSE, 
            new BigDecimal("200.00"));
        
        // Act & Assert
        mockMvc.perform(get("/api/transactions")
                .header("Authorization", "Bearer " + token)
                .param("from", LocalDate.now().toString())
                .param("to", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void getTransaction_WithValidId_ShouldReturnTransaction() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        Account account = createTestAccount(user);
        Transaction transaction = createTestTransaction(user, account, category, 
            TransactionType.EXPENSE, new BigDecimal("150.00"));
        
        // Act & Assert
        mockMvc.perform(get("/api/transactions/" + transaction.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(transaction.getId()))
                .andExpect(jsonPath("$.amount").value(150.00))
                .andExpect(jsonPath("$.type").value("EXPENSE"));
    }

    @Test
    void getTransaction_WithNonExistentId_ShouldReturn404() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/transactions/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTransaction_ShouldPerformSoftDelete() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        Account account = createTestAccount(user);
        Transaction transaction = createTestTransaction(user, account, category, 
            TransactionType.EXPENSE, new BigDecimal("150.00"));
        
        // Act & Assert
        mockMvc.perform(delete("/api/transactions/" + transaction.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        
        // Verify soft delete (not physically removed)
        Transaction deleted = transactionRepository.findById(transaction.getId()).orElse(null);
        assertNotNull(deleted);
        assertTrue(deleted.isDeleted());
        assertNotNull(deleted.getDeletedAt());
    }

    @Test
    void deleteTransaction_WithNonExistentId_ShouldReturn404() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(delete("/api/transactions/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTransaction_ShouldReturnUpdatedTransaction() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Category category = createTestCategory(CategoryType.EXPENSE);
        Account account = createTestAccount(user);
        Transaction transaction = createTestTransaction(user, account, category, 
            TransactionType.EXPENSE, new BigDecimal("150.00"));
        
        CreateTransactionRequest updateRequest = new CreateTransactionRequest(
            TransactionType.EXPENSE, new BigDecimal("200.00"), category.getId(),
            account.getId(), LocalDate.now(), "Updated notes"
        );
        
        // Act & Assert
        mockMvc.perform(put("/api/transactions/" + transaction.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(200.00))
                .andExpect(jsonPath("$.notes").value("Updated notes"));
    }
}