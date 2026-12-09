package com.pey.api.features.refunds.domain.entities;

import com.pey.api.features.refunds.domain.exceptions.InvalidRefundStatusException;

import java.util.Arrays;

public enum RefundStatus {
    PENDING,
    REVIEW,
    DONE;

    public static RefundStatus fromParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        return Arrays.stream(values())
                .filter(status -> status.name().equals(normalized))
                .findFirst()
                .orElseThrow(InvalidRefundStatusException::new);
    }
}
