package com.pey.api.features.sales.domain.exceptions;

public class ActiveSaleException extends RuntimeException {
    public ActiveSaleException() {
        super("La máquina ya tiene una venta activa");
    }
}
