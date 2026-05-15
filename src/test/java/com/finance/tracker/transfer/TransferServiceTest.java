package com.finance.tracker.transfer;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.account.AccountService;
import com.finance.tracker.account.AccountType;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.transaction.Transaction;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transfer.dto.CreateTransferRequest;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void createTransfer_ShouldCreateTransferCategoryWithEnglishNameWhenMissing() {
        Long userId = 1L;
        User user = new User();
        Account source = new Account("Source", AccountType.BANK_CARD, new BigDecimal("1000.00"), "AUD");
        Account destination = new Account("Destination", AccountType.BANK_CARD, BigDecimal.ZERO, "AUD");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndUserId(1L, userId)).thenReturn(Optional.of(source));
        when(accountRepository.findByIdAndUserId(2L, userId)).thenReturn(Optional.of(destination));
        when(accountService.computeBalance(userId, 1L)).thenReturn(new BigDecimal("1000.00"));
        when(categoryRepository.findActiveByNameAndType("Transfer", com.finance.tracker.category.CategoryType.EXPENSE))
            .thenReturn(Optional.empty());
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        transferService.createTransfer(userId, new CreateTransferRequest(1L, 2L, new BigDecimal("100.00"), "Savings"));

        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(categoryCaptor.capture());

        assertEquals("Transfer", categoryCaptor.getValue().getName());
        assertEquals("Transfer", categoryCaptor.getValue().getNameEn());
    }
}
