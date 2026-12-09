package com.pey.api.features.refunds.domain.exceptions;

public class InvalidRefundStatusException extends RuntimeException {
    public InvalidRefundStatusException() {
        super("El estado debe ser PENDING, REVIEW o DONE");
    }
}
