package com.finance.tracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.account.AccountType;
import com.finance.tracker.auth.dto.LoginRequest;
import com.finance.tracker.budget.Budget;
import com.finance.tracker.budget.BudgetRepository;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.transaction.Transaction;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    protected MockMvc mockMvc;

    @Autowired
    protected WebApplicationContext webApplicationContext;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected CategoryRepository categoryRepository;

    @Autowired
    protected AccountRepository accountRepository;

    @Autowired
    protected TransactionRepository transactionRepository;

    @Autowired
    protected BudgetRepository budgetRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
    }

    protected User createTestUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword(passwordEncoder.encode("password123"));
        return userRepository.save(user);
    }

    protected String getAuthToken(User user) throws Exception {
        LoginRequest loginRequest = new LoginRequest("testuser", "password123");
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).get("accessToken").asText();
    }

    protected Category createTestCategory(CategoryType type) {
        Category category = new Category();
        category.setName("Test Category");
        category.setNameEn("Test Category");
        category.setType(type);
        category.setIcon("test-icon");
        category.setDefault(false);
        return categoryRepository.save(category);
    }

    protected Account createTestAccount(User user) {
        Account account = new Account();
        account.setName("Test Account");
        account.setAccountType(AccountType.BANK_CARD);
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setCurrency("CNY");
        account.setUser(user);
        return accountRepository.save(account);
    }

    protected Transaction createTestTransaction(User user, Account account, Category category, 
                                                 TransactionType type, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setDate(LocalDate.now());
        transaction.setNotes("Test transaction");
        transaction.setCategory(category);
        transaction.setAccount(account);
        transaction.setUser(user);
        return transactionRepository.save(transaction);
    }
}