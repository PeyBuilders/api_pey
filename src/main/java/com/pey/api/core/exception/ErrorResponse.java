package com.pey.api.core.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(int status, String message, Map<String, String> errors, Instant timestamp) {
    public static ErrorResponse of(int status, String message) {
        return new ErrorResponse(status, message, null, Instant.now());
    }

    public static ErrorResponse of(int status, String message, Map<String, String> errors) {
        return new ErrorResponse(status, message, errors, Instant.now());
    }
}
