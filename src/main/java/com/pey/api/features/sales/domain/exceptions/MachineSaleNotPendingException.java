package com.pey.api.features.sales.domain.exceptions;

public class MachineSaleNotPendingException extends RuntimeException {
    public MachineSaleNotPendingException() {
        super("La venta no está pendiente para esta máquina");
    }
}
