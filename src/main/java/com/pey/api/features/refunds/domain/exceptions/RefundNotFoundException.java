package com.pey.api.features.refunds.domain.exceptions;

public class RefundNotFoundException extends RuntimeException {
    public RefundNotFoundException() {
        super("Pago no encontrado");
    }
}
