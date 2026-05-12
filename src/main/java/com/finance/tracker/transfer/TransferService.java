package com.finance.tracker.transfer;

import com.finance.tracker.account.Account;
import com.finance.tracker.account.AccountRepository;
import com.finance.tracker.account.AccountService;
import com.finance.tracker.category.Category;
import com.finance.tracker.category.CategoryRepository;
import com.finance.tracker.category.CategoryType;
import com.finance.tracker.transaction.Transaction;
import com.finance.tracker.transaction.TransactionRepository;
import com.finance.tracker.transaction.TransactionType;
import com.finance.tracker.transfer.dto.CreateTransferRequest;
import com.finance.tracker.transfer.dto.TransferPairResponse;
import com.finance.tracker.transfer.dto.TransferResponse;
import com.finance.tracker.user.User;
import com.finance.tracker.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final TransferRepository transferRepository;
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final AccountService accountService;

    public TransferResponse createTransfer(Long userId, CreateTransferRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        Account sourceAccount = accountRepository.findByIdAndUserId(request.sourceAccountId(), userId)
            .orElseThrow(() -> new EntityNotFoundException("Source account not found: " + request.sourceAccountId()));

        Account destinationAccount = accountRepository.findByIdAndUserId(request.destinationAccountId(), userId)
            .orElseThrow(() -> new EntityNotFoundException("Destination account not found: " + request.destinationAccountId()));

        BigDecimal currentBalance = accountService.computeBalance(userId, request.sourceAccountId());
        if (currentBalance.compareTo(request.amount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance in source account. Available: " + currentBalance);
        }

        Category transferCategory = categoryRepository.findAll().stream()
            .filter(c -> c.getName().equals("Transfer") && c.getType() == CategoryType.EXPENSE)
            .findFirst()
            .orElseGet(() -> {
                Category newCategory = new Category();
                newCategory.setName("Transfer");
                newCategory.setType(CategoryType.EXPENSE);
                newCategory.setDefault(false);
                return categoryRepository.save(newCategory);
            });

        LocalDate transferDate = LocalDate.now();

        Transaction debitTransaction = new Transaction(
            TransactionType.EXPENSE,
            request.amount(),
            transferDate,
            "Transfer to " + destinationAccount.getName(),
            transferCategory,
            sourceAccount
        );
        debitTransaction.setUser(user);
        Transaction savedDebit = transactionRepository.save(debitTransaction);

        Transaction creditTransaction = new Transaction(
            TransactionType.INCOME,
            request.amount(),
            transferDate,
            "Transfer from " + sourceAccount.getName(),
            transferCategory,
            destinationAccount
        );
        creditTransaction.setUser(user);
        Transaction savedCredit = transactionRepository.save(creditTransaction);

        Transfer transfer = new Transfer();
        transfer.setSourceAccount(sourceAccount);
        transfer.setDestinationAccount(destinationAccount);
        transfer.setAmount(request.amount());
        transfer.setDescription(request.description());
        transfer.setTransferDate(transferDate);
        transfer.setDebitTransaction(savedDebit);
        transfer.setCreditTransaction(savedCredit);
        transfer.setUser(user);
        Transfer savedTransfer = transferRepository.save(transfer);

        savedDebit.setTransfer(savedTransfer);
        savedCredit.setTransfer(savedTransfer);
        transactionRepository.save(savedDebit);
        transactionRepository.save(savedCredit);

        log.info("Transfer created: {} -> {} amount={} by user={}",
            sourceAccount.getId(), destinationAccount.getId(), request.amount(), userId);

        return TransferResponse.from(savedTransfer);
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> findTransfers(Long userId, Pageable pageable) {
        return transferRepository.findByUserId(userId, pageable)
            .map(TransferResponse::from);
    }

    @Transactional(readOnly = true)
    public TransferResponse findById(Long userId, Long id) {
        Transfer transfer = transferRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new EntityNotFoundException("Transfer not found: " + id));
        return TransferResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public Page<TransferResponse> findByAccountId(Long userId, Long accountId, Pageable pageable) {
        accountRepository.findByIdAndUserId(accountId, userId)
            .orElseThrow(() -> new EntityNotFoundException("Account not found: " + accountId));
        return transferRepository.findByAccountId(accountId, pageable)
            .map(TransferResponse::from);
    }

    @Transactional(readOnly = true)
    public TransferPairResponse findTransferPair(Long userId, Long transferId) {
        Transfer transfer = transferRepository.findByIdAndUserId(transferId, userId)
            .orElseThrow(() -> new EntityNotFoundException("Transfer not found: " + transferId));

        return new TransferPairResponse(
            transfer.getId(),
            transfer.getAmount(),
            transfer.getTransferDate(),
            transfer.getDescription(),
            com.finance.tracker.transaction.dto.TransactionResponse.from(transfer.getDebitTransaction()),
            com.finance.tracker.transaction.dto.TransactionResponse.from(transfer.getCreditTransaction())
        );
    }
}
