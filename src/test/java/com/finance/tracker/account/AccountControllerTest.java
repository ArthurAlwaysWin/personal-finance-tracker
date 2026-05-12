package com.finance.tracker.account;

import com.finance.tracker.BaseIntegrationTest;
import com.finance.tracker.account.dto.CreateAccountRequest;
import com.finance.tracker.account.dto.UpdateAccountRequest;
import com.finance.tracker.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountControllerTest extends BaseIntegrationTest {

    @Test
    void createAccount_ShouldReturn201() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        CreateAccountRequest request = new CreateAccountRequest(
            "Test Account", AccountType.BANK_CARD, new BigDecimal("1000.00"), "CNY"
        );
        
        // Act & Assert
        MvcResult result = mockMvc.perform(post("/api/accounts")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Account"))
                .andExpect(jsonPath("$.accountType").value("BANK_CARD"))
                .andExpect(jsonPath("$.initialBalance").value(1000.00))
                .andExpect(jsonPath("$.currency").value("CNY"))
                .andReturn();
        
        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
        assertTrue(response.contains("Test Account"));
        assertTrue(response.contains("BANK_CARD"));
    }

    @Test
    void createAccount_WithoutAuth_ShouldReturn401() throws Exception {
        CreateAccountRequest request = new CreateAccountRequest(
            "Test Account", AccountType.BANK_CARD, new BigDecimal("1000.00"), "CNY"
        );

        int status = mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getStatus();

        assertTrue(status == 401 || status == 403,
            "Expected 401 or 403 but got " + status);
    }

    @Test
    void listAccounts_ShouldReturnPaginatedResults() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Create 5 accounts
        for (int i = 1; i <= 5; i++) {
            createTestAccount(user);
        }
        
        // Act & Assert
        mockMvc.perform(get("/api/accounts")
                .header("Authorization", "Bearer " + token)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(5));
    }

    @Test
    void getAccount_WithValidId_ShouldReturnAccount() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Account account = createTestAccount(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/accounts/" + account.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account.getId()))
                .andExpect(jsonPath("$.name").value("Test Account"))
                .andExpect(jsonPath("$.accountType").value("BANK_CARD"))
                .andExpect(jsonPath("$.initialBalance").value(1000.00))
                .andExpect(jsonPath("$.currency").value("CNY"));
    }

    @Test
    void getAccount_WithNonExistentId_ShouldReturn404() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/accounts/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateAccount_ShouldReturnUpdatedAccount() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Account account = createTestAccount(user);
        
        UpdateAccountRequest request = new UpdateAccountRequest(
            "Updated Account", AccountType.ALIPAY, new BigDecimal("2000.00"), "USD"
        );
        
        // Act & Assert
        mockMvc.perform(put("/api/accounts/" + account.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Account"))
                .andExpect(jsonPath("$.accountType").value("ALIPAY"))
                .andExpect(jsonPath("$.initialBalance").value(2000.00))
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    void deleteAccount_ShouldPerformSoftDelete() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        Account account = createTestAccount(user);
        
        // Act & Assert
        mockMvc.perform(delete("/api/accounts/" + account.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        
        // Verify soft delete (not physically removed)
        Account deleted = accountRepository.findById(account.getId()).orElse(null);
        assertNotNull(deleted);
        assertTrue(deleted.isDeleted());
        assertNotNull(deleted.getDeletedAt());
    }

    @Test
    void deleteAccount_WithNonExistentId_ShouldReturn404() throws Exception {
        // Arrange
        User user = createTestUser();
        String token = getAuthToken(user);
        
        // Act & Assert
        mockMvc.perform(delete("/api/accounts/999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}