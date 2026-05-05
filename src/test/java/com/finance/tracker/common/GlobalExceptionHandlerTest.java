package com.finance.tracker.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = factory.getValidator();

    record TestRequest(
        @NotBlank(message = "must not be blank")
        String name,
        @Positive(message = "must be greater than 0")
        BigDecimal amount
    ) {}

    @Test
    void blankName_ReturnsNotBlankViolation() {
        TestRequest request = new TestRequest("", BigDecimal.TEN);
        Set<ConstraintViolation<TestRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("must not be blank")));
    }

    @Test
    void negativeAmount_ReturnsPositiveViolation() {
        TestRequest request = new TestRequest("valid", new BigDecimal("-5"));
        Set<ConstraintViolation<TestRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().equals("must be greater than 0")));
    }

    @Test
    void validRequest_NoViolations() {
        TestRequest request = new TestRequest("valid", BigDecimal.TEN);
        Set<ConstraintViolation<TestRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }
}
