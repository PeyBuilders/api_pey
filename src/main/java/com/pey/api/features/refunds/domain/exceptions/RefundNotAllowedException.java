package com.pey.api.features.refunds.domain.exceptions;

public class RefundNotAllowedException extends RuntimeException {
    public RefundNotAllowedException() {
        super("Este pago no se puede devolver: solo se devuelve un pago aplicado si la venta terminó en DELIVERY_FAILED");
    }
}
