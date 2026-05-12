package com.finance.tracker.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication response with JWT tokens")
public record AuthResponse(
        @Schema(description = "Access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @Schema(description = "Refresh token", example = "550e8400-e29b-41d4-a716-446655440000")
        String refreshToken,

        @Schema(description = "Token type", example = "Bearer")
        String tokenType
) {
        public AuthResponse(String accessToken, String refreshToken) {
                this(accessToken, refreshToken, "Bearer");
        }
}
