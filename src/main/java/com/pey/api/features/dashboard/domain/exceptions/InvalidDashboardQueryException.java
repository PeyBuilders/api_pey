package com.pey.api.features.dashboard.domain.exceptions;

public class InvalidDashboardQueryException extends RuntimeException {
    public InvalidDashboardQueryException(String message) {
        super(message);
    }
}
