package com.finance.tracker.transaction;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finance.tracker.transaction.dto.TransactionExportRequest;
import com.finance.tracker.transaction.dto.TransactionResponse;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class TransactionExportService {

    private final TransactionRepository transactionRepository;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter CSV_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter CSV_DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILENAME_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public byte[] exportTransactions(Long userId, TransactionExportRequest request) {
        String format = request.format();
        if (!"CSV".equals(format) && !"JSON".equals(format)) {
            throw new IllegalArgumentException("Unsupported export format: " + format + ". Use CSV or JSON.");
        }

        Specification<Transaction> spec = buildSpecification(userId, request);
        List<Transaction> transactions = transactionRepository.findAll(spec);

        Set<ExportableField> fields = request.fields();
        if (fields == null || fields.isEmpty()) {
            fields = Set.of(ExportableField.values());
        }

        if ("CSV".equals(format)) {
            return generateCsv(transactions, fields);
        } else {
            return generateJson(transactions, fields);
        }
    }

    public String generateFilename(String format) {
        String date = LocalDate.now().format(FILENAME_DATE_FORMATTER);
        return "transactions_" + date + "." + format.toLowerCase();
    }

    private byte[] generateCsv(List<Transaction> transactions, Set<ExportableField> fields) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {

            // Write BOM for Excel compatibility
            writer.write('\uFEFF');

            // Write headers
            List<ExportableField> fieldList = new ArrayList<>(fields);
            String headers = fieldList.stream()
                .map(ExportableField::getDisplayName)
                .collect(Collectors.joining(","));
            writer.println(headers);

            // Write data rows
            for (Transaction tx : transactions) {
                List<String> values = new ArrayList<>();
                for (ExportableField field : fieldList) {
                    values.add(escapeCsvField(getFieldValue(tx, field)));
                }
                writer.println(String.join(",", values));
            }

            writer.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            log.error("Error generating CSV export", e);
            throw new RuntimeException("Failed to generate CSV export", e);
        }
    }

    private byte[] generateJson(List<Transaction> transactions, Set<ExportableField> fields) {
        try {
            ObjectMapper mapper = objectMapper.copy();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            List<Map<String, Object>> exportData = new ArrayList<>();
            for (Transaction tx : transactions) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (ExportableField field : fields) {
                    row.put(field.name().toLowerCase(), getFieldValue(tx, field));
                }
                exportData.add(row);
            }

            Map<String, Object> wrapper = new LinkedHashMap<>();
            wrapper.put("exportDate", LocalDateTime.now().format(CSV_DATETIME_FORMATTER));
            wrapper.put("totalRecords", transactions.size());
            wrapper.put("transactions", exportData);

            return mapper.writeValueAsBytes(wrapper);
        } catch (IOException e) {
            log.error("Error generating JSON export", e);
            throw new RuntimeException("Failed to generate JSON export", e);
        }
    }

    private String getFieldValue(Transaction tx, ExportableField field) {
        return switch (field) {
            case DATE -> tx.getDate() != null ? tx.getDate().format(CSV_DATE_FORMATTER) : "";
            case TYPE -> tx.getType() != null ? tx.getType().name() : "";
            case AMOUNT -> tx.getAmount() != null ? tx.getAmount().toPlainString() : "";
            case CATEGORY -> tx.getCategory() != null ? tx.getCategory().getName() : "";
            case ACCOUNT -> tx.getAccount() != null ? tx.getAccount().getName() : "";
            case DESCRIPTION -> tx.getNotes() != null ? tx.getNotes() : "";
            case NOTES -> tx.getNotes() != null ? tx.getNotes() : "";
            case CREATED_AT -> tx.getCreatedAt() != null ? tx.getCreatedAt().format(CSV_DATETIME_FORMATTER) : "";
        };
    }

    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }

    private Specification<Transaction> buildSpecification(Long userId, TransactionExportRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("id"), userId));
            predicates.add(cb.isNull(root.get("deletedAt")));

            if (request.query() != null && !request.query().isBlank()) {
                String pattern = "%" + request.query().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("notes")), pattern));
            }

            if (request.categoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), request.categoryId()));
            }

            if (request.accountId() != null) {
                predicates.add(cb.equal(root.get("account").get("id"), request.accountId()));
            }

            if (request.minAmount() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), request.minAmount()));
            }

            if (request.maxAmount() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("amount"), request.maxAmount()));
            }

            if (request.startDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("date"), request.startDate()));
            }

            if (request.endDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("date"), request.endDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
