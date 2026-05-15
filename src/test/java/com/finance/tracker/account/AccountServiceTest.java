package com.finance.tracker.account;

import com.finance.tracker.account.dto.AccountResponse;
import com.finance.tracker.account.dto.CreateAccountRequest;
import com.finance.tracker.account.dto.UpdateAccountRequest;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void findAll_ShouldReturnPageOfAccounts() {
        // Arrange
        Long userId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        
        Account account1 = new Account();
        account1.setName("Account 1");
        account1.setAccountType(AccountType.BANK_CARD);
        account1.setInitialBalance(new BigDecimal("1000.00"));
        account1.setCurrency("CNY");
        
        Account account2 = new Account();
        account2.setName("Account 2");
        account2.setAccountType(AccountType.ALIPAY);
        account2.setInitialBalance(new BigDecimal("500.00"));
        account2.setCurrency("CNY");
        
        List<Account> accounts = Arrays.asList(account1, account2);
        Page<Account> accountPage = new PageImpl<>(accounts, pageable, accounts.size());
        
        when(accountRepository.findByUserId(userId, pageable)).thenReturn(accountPage);
        
        // Act
        Page<AccountResponse> result = accountService.findAll(userId, false, pageable);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Account 1", result.getContent().get(0).name());
        assertEquals("Account 2", result.getContent().get(1).name());
        
        verify(accountRepository).findByUserId(userId, pageable);
    }

    @Test
    void findById_WithValidId_ShouldReturnAccount() {
        // Arrange
        Long userId = 1L;
        Long accountId = 1L;
        
        Account account = new Account();
        account.setName("Test Account");
        account.setAccountType(AccountType.BANK_CARD);
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setCurrency("CNY");
        
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        
        // Act
        AccountResponse result = accountService.findById(userId, accountId);
        
        // Assert
        assertNotNull(result);
        assertEquals("Test Account", result.name());
        assertEquals("BANK_CARD", result.accountType());
        assertEquals(new BigDecimal("1000.00"), result.initialBalance());
        assertEquals("CNY", result.currency());
        
        verify(accountRepository).findByIdAndUserId(accountId, userId);
    }

    @Test
    void findById_WithNonExistentId_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        Long accountId = 999L;
        
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            accountService.findById(userId, accountId);
        });
        
        verify(accountRepository).findByIdAndUserId(accountId, userId);
    }

    @Test
    void create_WithValidData_ShouldReturnCreatedAccount() {
        // Arrange
        Long userId = 1L;
        
        User user = new User();
        user.setUsername("testuser");
        
        Account account = new Account();
        account.setName("New Account");
        account.setAccountType(AccountType.BANK_CARD);
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setCurrency("CNY");
        account.setUser(user);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        CreateAccountRequest request = new CreateAccountRequest(
            "New Account", AccountType.BANK_CARD, new BigDecimal("1000.00"), "CNY"
        );
        
        // Act
        AccountResponse result = accountService.create(userId, request);
        
        // Assert
        assertNotNull(result);
        assertEquals("New Account", result.name());
        assertEquals("BANK_CARD", result.accountType());
        assertEquals(new BigDecimal("1000.00"), result.initialBalance());
        assertEquals("CNY", result.currency());
        
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void create_WithNonExistentUser_ShouldThrowException() {
        // Arrange
        Long userId = 999L;
        
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        CreateAccountRequest request = new CreateAccountRequest(
            "New Account", AccountType.BANK_CARD, new BigDecimal("1000.00"), "CNY"
        );
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            accountService.create(userId, request);
        });
        
        verify(accountRepository, never()).save(any());
    }

    @Test
    void update_WithValidData_ShouldReturnUpdatedAccount() {
        // Arrange
        Long userId = 1L;
        Long accountId = 1L;
        
        Account existingAccount = new Account();
        existingAccount.setName("Old Name");
        existingAccount.setAccountType(AccountType.BANK_CARD);
        existingAccount.setInitialBalance(new BigDecimal("500.00"));
        existingAccount.setCurrency("CNY");
        
        Account updatedAccount = new Account();
        updatedAccount.setName("New Name");
        updatedAccount.setAccountType(AccountType.ALIPAY);
        updatedAccount.setInitialBalance(new BigDecimal("1000.00"));
        updatedAccount.setCurrency("USD");
        
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(existingAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(updatedAccount);
        
        UpdateAccountRequest request = new UpdateAccountRequest(
            "New Name", AccountType.ALIPAY, new BigDecimal("1000.00"), "USD"
        );
        
        // Act
        AccountResponse result = accountService.update(userId, accountId, request);
        
        // Assert
        assertNotNull(result);
        assertEquals("New Name", result.name());
        assertEquals("ALIPAY", result.accountType());
        assertEquals(new BigDecimal("1000.00"), result.initialBalance());
        assertEquals("USD", result.currency());
        
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void softDelete_WithValidAccount_ShouldMarkAsDeleted() {
        // Arrange
        Long userId = 1L;
        Long accountId = 1L;
        
        User user = new User();
        user.setUsername("testuser");
        
        Account account = new Account();
        account.setName("Test Account");
        account.setUser(user);
        
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // Act
        accountService.softDelete(userId, accountId);
        
        // Assert
        assertTrue(account.isDeleted());
        assertNotNull(account.getDeletedAt());
        verify(accountRepository).save(account);
    }

    @Test
    void restore_WithDeletedAccount_ShouldRestoreAccount() {
        // Arrange
        Long userId = 1L;
        Long accountId = 1L;

        User user = new User();
        user.setUsername("testuser");

        Account account = new Account();
        account.setName("Deleted Account");
        account.setAccountType(AccountType.BANK_CARD);
        account.setInitialBalance(BigDecimal.ZERO);
        account.setCurrency("CNY");
        account.setUser(user);
        account.softDelete();

        // The restore method filters by user ID, so we mock findByIdIncludingDeleted
        // to return the account directly, and the filter checks getUser().getId()
        // Since BaseEntity ID is auto-generated and null for new entities,
        // we use a custom answer to simulate the filter behavior
        when(accountRepository.findByIdIncludingDeleted(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        // We need to set user ID for the filter to work.
        // Use reflection since BaseEntity has no setter
        try {
            java.lang.reflect.Field idField = user.getClass().getSuperclass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(user, userId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        AccountResponse result = accountService.restore(userId, accountId);

        assertNotNull(result);
        assertFalse(account.isDeleted());
        assertNull(account.getDeletedAt());
        verify(accountRepository).save(account);
    }

    @Test
    void computeBalance_ShouldIncludeInitialBalance() {
        Long userId = 1L;
        Long accountId = 1L;

        Account account = new Account();
        account.setInitialBalance(new BigDecimal("1000.00"));

        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.sumAmountByAccountIdAndType(accountId, TransactionType.INCOME))
            .thenReturn(new BigDecimal("250.00"));
        when(transactionRepository.sumAmountByAccountIdAndType(accountId, TransactionType.EXPENSE))
            .thenReturn(new BigDecimal("100.00"));

        BigDecimal result = accountService.computeBalance(userId, accountId);

        assertEquals(new BigDecimal("1150.00"), result);
    }
}
