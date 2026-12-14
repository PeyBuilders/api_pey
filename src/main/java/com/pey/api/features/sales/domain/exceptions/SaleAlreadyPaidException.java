package com.pey.api.features.sales.domain.exceptions;

public class SaleAlreadyPaidException extends RuntimeException {
    public SaleAlreadyPaidException() {
        super("La venta ya está pagada");
    }
}
