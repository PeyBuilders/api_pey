package com.pey.api.features.sales.domain.exceptions;

public class SaleUnavailableException extends RuntimeException {
    public SaleUnavailableException() {
        super("El carril no está disponible para realizar una venta");
    }
}
