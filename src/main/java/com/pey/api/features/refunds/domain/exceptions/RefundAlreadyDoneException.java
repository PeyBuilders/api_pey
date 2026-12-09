package com.pey.api.features.refunds.domain.exceptions;

public class RefundAlreadyDoneException extends RuntimeException {
    public RefundAlreadyDoneException() {
        super("Este pago ya fue devuelto");
    }
}
