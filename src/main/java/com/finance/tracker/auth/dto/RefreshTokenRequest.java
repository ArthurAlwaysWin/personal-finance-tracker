package com.finance.tracker.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request object for refreshing JWT token")
public record RefreshTokenRequest(
        @Schema(description = "Refresh token", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
        @NotBlank String refreshToken
) {}
