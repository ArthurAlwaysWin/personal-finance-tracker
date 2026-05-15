package com.finance.tracker.transaction;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.transaction.dto.CreateTransactionRequest;
import com.finance.tracker.transaction.dto.TransactionResponse;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void createExpenseTransaction_ShouldReturnTransactionResponse() {
        // Arrange
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("150.00");
        
        User user = new User();
        user.setUsername("testuser");
        
        Account account = new Account();
        account.setName("Test Account");
        
        Category category = new Category();
        category.setName("Food");
        category.setType(CategoryType.EXPENSE);
        
        Transaction transaction = new Transaction();
        transaction.setType(TransactionType.EXPENSE);
        transaction.setAmount(amount);
        transaction.setDate(LocalDate.now());
        transaction.setNotes("Lunch");
        transaction.setCategory(category);
        transaction.setAccount(account);
        transaction.setUser(user);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(1L)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUserId(1L, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE, amount, 1L, 1L, LocalDate.now(), "Lunch"
        );
        
        // Act
        TransactionResponse response = transactionService.create(userId, request);
        
        // Assert
        assertNotNull(response);
        assertEquals(amount, response.amount());
        assertEquals(TransactionType.EXPENSE.name(), response.type());
        assertEquals("Food", response.categoryName());
        assertEquals("Test Account", response.accountName());
        
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createIncomeTransaction_ShouldReturnTransactionResponse() {
        // Arrange
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("500.00");
        
        User user = new User();
        user.setUsername("testuser");
        
        Account account = new Account();
        account.setName("Test Account");
        
        Category category = new Category();
        category.setName("Salary");
        category.setType(CategoryType.INCOME);
        
        Transaction transaction = new Transaction();
        transaction.setType(TransactionType.INCOME);
        transaction.setAmount(amount);
        transaction.setDate(LocalDate.now());
        transaction.setNotes("May salary");
        transaction.setCategory(category);
        transaction.setAccount(account);
        transaction.setUser(user);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(1L)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUserId(1L, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.INCOME, amount, 1L, 1L, LocalDate.now(), "May salary"
        );
        
        // Act
        TransactionResponse response = transactionService.create(userId, request);
        
        // Assert
        assertNotNull(response);
        assertEquals(amount, response.amount());
        assertEquals(TransactionType.INCOME.name(), response.type());
        assertEquals("Salary", response.categoryName());
        assertEquals("Test Account", response.accountName());
        
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createTransaction_WithNonExistentUser_ShouldThrowException() {
        // Arrange
        Long userId = 999L;
        BigDecimal amount = new BigDecimal("100.00");
        
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE, amount, 1L, 1L, LocalDate.now(), "Test"
        );
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            transactionService.create(userId, request);
        });
        
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransaction_WithNonExistentCategory_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("100.00");
        
        User user = new User();
        user.setUsername("testuser");
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(999L)).thenReturn(Optional.empty());
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE, amount, 999L, 1L, LocalDate.now(), "Test"
        );
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            transactionService.create(userId, request);
        });
        
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransaction_WithNonExistentAccount_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        BigDecimal amount = new BigDecimal("100.00");
        
        User user = new User();
        user.setUsername("testuser");
        
        Category category = new Category();
        category.setName("Food");
        category.setType(CategoryType.EXPENSE);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findActiveById(1L)).thenReturn(Optional.of(category));
        when(accountRepository.findByIdAndUserId(999L, userId)).thenReturn(Optional.empty());
        
        CreateTransactionRequest request = new CreateTransactionRequest(
            TransactionType.EXPENSE, amount, 1L, 999L, LocalDate.now(), "Test"
        );
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            transactionService.create(userId, request);
        });
        
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void softDelete_WithValidTransaction_ShouldMarkAsDeleted() {
        // Arrange
        Long userId = 1L;
        Long transactionId = 1L;
        
        User user = new User();
        user.setUsername("testuser");
        
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        
        // Act
        transactionService.softDelete(userId, transactionId);
        
        // Assert
        assertTrue(transaction.isDeleted());
        assertNotNull(transaction.getDeletedAt());
        verify(transactionRepository).save(transaction);
    }

    @Test
    void softDelete_WithNonExistentTransaction_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        Long transactionId = 999L;
        
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            transactionService.softDelete(userId, transactionId);
        });
        
        verify(transactionRepository, never()).save(any());
    }
}
