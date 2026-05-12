package com.finance.tracker.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request object for user login")
public record LoginRequest(
        @Schema(description = "Username", example = "john_doe", required = true)
        @NotBlank String username,

        @Schema(description = "Password", example = "Password123", required = true)
        @NotBlank String password
) {}
