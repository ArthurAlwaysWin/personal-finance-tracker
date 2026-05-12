package com.finance.tracker.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request object for user registration")
public record RegisterRequest(
        @Schema(description = "Username", example = "john_doe", required = true)
        @NotBlank
        @Size(min = 3, max = 20)
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username must be alphanumeric or underscore")
        String username,

        @Schema(description = "Email address", example = "john@example.com", required = true)
        @NotBlank
        @Email
        String email,

        @Schema(description = "Password", example = "Password123", required = true)
        @NotBlank
        @Size(min = 8, max = 100)
        @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).+$", message = "password must contain at least one letter and one digit")
        String password
) {}
