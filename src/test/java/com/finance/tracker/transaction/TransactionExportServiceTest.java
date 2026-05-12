package com.finance.tracker.transaction;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.tracker.account.Account;
import com.finance.tracker.category.Category;
import com.finance.tracker.transaction.dto.TransactionExportRequest;
import com.finance.tracker.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionExportServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private TransactionExportService transactionExportService;

    @Test
    void exportTransactions_WithCsvFormat_ShouldReturnCsvBytes() {
        // Arrange
        Long userId = 1L;
        List<Transaction> transactions = createSampleTransactions();
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(transactions);

        TransactionExportRequest request = new TransactionExportRequest(
            "CSV", null, null, null, null, null, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        String csvContent = new String(result, StandardCharsets.UTF_8);
        assertTrue(csvContent.contains("Date"));
        assertTrue(csvContent.contains("Type"));
        assertTrue(csvContent.contains("Amount"));
        assertTrue(csvContent.contains("Category"));
        assertTrue(csvContent.contains("Account"));
        assertTrue(csvContent.contains("2026-05-10"));
        assertTrue(csvContent.contains("EXPENSE"));
        assertTrue(csvContent.contains("50.00"));
        assertTrue(csvContent.contains("Food"));
        assertTrue(csvContent.contains("Main Bank Card"));
    }

    @Test
    void exportTransactions_WithJsonFormat_ShouldReturnJsonBytes() throws Exception {
        // Arrange
        Long userId = 1L;
        List<Transaction> transactions = createSampleTransactions();
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(transactions);

        TransactionExportRequest request = new TransactionExportRequest(
            "JSON", null, null, null, null, null, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        JsonNode jsonNode = objectMapper.readTree(result);
        assertTrue(jsonNode.has("exportDate"));
        assertTrue(jsonNode.has("totalRecords"));
        assertTrue(jsonNode.has("transactions"));
        assertEquals(2, jsonNode.get("totalRecords").asInt());
        assertEquals(2, jsonNode.get("transactions").size());
    }

    @Test
    void exportTransactions_WithSelectedFields_ShouldReturnOnlySelectedColumns() {
        // Arrange
        Long userId = 1L;
        List<Transaction> transactions = createSampleTransactions();
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(transactions);

        Set<ExportableField> fields = Set.of(ExportableField.DATE, ExportableField.AMOUNT);
        TransactionExportRequest request = new TransactionExportRequest(
            "CSV", null, null, fields, null, null, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        String csvContent = new String(result, StandardCharsets.UTF_8);
        String[] lines = csvContent.split("\n");
        String header = lines[0];
        assertTrue(header.contains("Date"));
        assertTrue(header.contains("Amount"));
        assertFalse(header.contains("Type"));
        assertFalse(header.contains("Category"));
    }

    @Test
    void exportTransactions_WithDateRangeFilter_ShouldFilterTransactions() {
        // Arrange
        Long userId = 1L;
        List<Transaction> transactions = createSampleTransactions();
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(transactions);

        TransactionExportRequest request = new TransactionExportRequest(
            "CSV", 
            LocalDate.of(2026, 5, 1), 
            LocalDate.of(2026, 5, 15), 
            null, null, null, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        verify(transactionRepository).findAll(any(Specification.class));
    }

    @Test
    void exportTransactions_WithCategoryFilter_ShouldFilterTransactions() {
        // Arrange
        Long userId = 1L;
        List<Transaction> transactions = createSampleTransactions();
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(transactions);

        TransactionExportRequest request = new TransactionExportRequest(
            "CSV", null, null, null, null, 1L, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        verify(transactionRepository).findAll(any(Specification.class));
    }

    @Test
    void exportTransactions_WithEmptyResult_ShouldReturnEmptyExport() {
        // Arrange
        Long userId = 1L;
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(List.of());

        TransactionExportRequest request = new TransactionExportRequest(
            "CSV", null, null, null, null, null, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        String csvContent = new String(result, StandardCharsets.UTF_8);
        // Remove BOM if present
        if (csvContent.charAt(0) == '\uFEFF') {
            csvContent = csvContent.substring(1);
        }
        String[] lines = csvContent.split("\n");
        assertEquals(1, lines.length); // header only
        assertTrue(lines[0].contains("Date"));
    }

    @Test
    void exportTransactions_WithInvalidFormat_ShouldThrowException() {
        // Arrange
        Long userId = 1L;
        TransactionExportRequest request = new TransactionExportRequest(
            "PDF", null, null, null, null, null, null, null, null
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionExportService.exportTransactions(userId, request);
        });
    }

    @Test
    void generateFilename_ShouldReturnCorrectFilename() {
        // Arrange
        String format = "CSV";

        // Act
        String filename = transactionExportService.generateFilename(format);

        // Assert
        assertNotNull(filename);
        assertTrue(filename.startsWith("transactions_"));
        assertTrue(filename.endsWith(".csv"));
        assertTrue(filename.matches("transactions_\\d{4}-\\d{2}-\\d{2}\\.csv"));
    }

    @Test
    void exportTransactions_WithAllFields_ShouldIncludeAllColumns() {
        // Arrange
        Long userId = 1L;
        List<Transaction> transactions = createSampleTransactions();
        when(transactionRepository.findAll(any(Specification.class))).thenReturn(transactions);

        TransactionExportRequest request = new TransactionExportRequest(
            "CSV", null, null, Set.of(ExportableField.values()), null, null, null, null, null
        );

        // Act
        byte[] result = transactionExportService.exportTransactions(userId, request);

        // Assert
        assertNotNull(result);
        String csvContent = new String(result, StandardCharsets.UTF_8);
        String[] lines = csvContent.split("\n");
        String header = lines[0];
        for (ExportableField field : ExportableField.values()) {
            assertTrue(header.contains(field.getDisplayName()), 
                "Header should contain field: " + field.getDisplayName());
        }
    }

    private List<Transaction> createSampleTransactions() {
        User user = new User();
        user.setUsername("testuser");

        Category foodCategory = new Category();
        foodCategory.setName("Food");

        Account account = new Account();
        account.setName("Main Bank Card");

        Transaction tx1 = new Transaction();
        tx1.setType(TransactionType.EXPENSE);
        tx1.setAmount(new BigDecimal("50.00"));
        tx1.setDate(LocalDate.of(2026, 5, 10));
        tx1.setNotes("Lunch");
        tx1.setCategory(foodCategory);
        tx1.setAccount(account);
        tx1.setUser(user);

        Transaction tx2 = new Transaction();
        tx2.setType(TransactionType.INCOME);
        tx2.setAmount(new BigDecimal("1000.00"));
        tx2.setDate(LocalDate.of(2026, 5, 5));
        tx2.setNotes("Salary");
        tx2.setCategory(foodCategory);
        tx2.setAccount(account);
        tx2.setUser(user);

        return List.of(tx1, tx2);
    }
}