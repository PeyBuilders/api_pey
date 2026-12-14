package com.pey.api.features.sales.domain.exceptions;

public class SaleNotFoundException extends RuntimeException {
    public SaleNotFoundException() {
        super("Venta no encontrada");
    }
}
