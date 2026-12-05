package com.pey.api.features.payments.domain.exceptions;

public class PaymentAlreadyRefundedException extends RuntimeException {
    public PaymentAlreadyRefundedException() {
        super("El pago ya fue reembolsado");
    }
}
