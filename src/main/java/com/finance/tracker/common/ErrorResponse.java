package com.finance.tracker.common;

import java.util.Map;

public record ErrorResponse(
    String message,
    Map<String, String> errors
) {
    public ErrorResponse(String message) {
        this(message, null);
    }
}
