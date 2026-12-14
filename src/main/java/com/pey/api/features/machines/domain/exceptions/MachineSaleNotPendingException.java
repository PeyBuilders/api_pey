package com.pey.api.features.machines.domain.exceptions;

public class MachineSaleNotPendingException extends RuntimeException {
    public MachineSaleNotPendingException() {
        super("La venta no está pendiente para esta máquina");
    }
}
