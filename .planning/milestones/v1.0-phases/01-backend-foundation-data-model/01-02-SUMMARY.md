---
phase: 01-backend-foundation-data-model
plan: 01-02
subsystem: common
status: complete
created: 2026-05-05
tags: [base-entity, soft-delete, error-handling, jackson, validation]
key-files:
  created:
    - src/main/java/com/finance/tracker/common/BaseEntity.java
    - src/main/java/com/finance/tracker/common/SoftDeletable.java
    - src/main/java/com/finance/tracker/common/ErrorResponse.java
    - src/main/java/com/finance/tracker/common/GlobalExceptionHandler.java
    - src/main/java/com/finance/tracker/config/JacksonConfig.java
    - src/test/java/com/finance/tracker/common/GlobalExceptionHandlerTest.java
metrics:
  files_created: 6
  commits: 3
---

## Self-Check: PASSED

- [x] `mvn compile` exits 0
- [x] BaseEntity has @MappedSuperclass, @PrePersist, @PreUpdate, GenerationType.IDENTITY
- [x] All imports use jakarta.persistence.* (zero javax.*)
- [x] SoftDeletable defines isDeleted(), softDelete(), restore()
- [x] GlobalExceptionHandler handles MethodArgumentNotValidException → 400 with field-level {"errors": {...}}
- [x] GlobalExceptionHandler handles EntityNotFoundException → 404
- [x] GlobalExceptionHandler handles generic Exception → 500 with safe message
- [x] JacksonConfig disables WRITE_DATES_AS_TIMESTAMPS, sets NON_NULL
- [x] `mvn test -Dtest=GlobalExceptionHandlerTest` exits 0 (3/3 tests pass)

## Deviations

- JacksonConfig omits JavaTimeModule registration (package `com.fasterxml.jackson.datatype.jsr310` not available in Spring Boot 4.0.6 classpath). Date serialization relies on `spring.jackson.serialization.write-dates-as-timestamps: false` in application.yml instead.
- Test simplified from @WebMvcTest (@Spring Boot test annotations unavailable) to direct Validator-based unit test. Still verifies D-13 validation error message format.
