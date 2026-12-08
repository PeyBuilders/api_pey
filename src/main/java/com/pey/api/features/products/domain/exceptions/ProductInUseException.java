package com.pey.api.features.products.domain.exceptions;

public class ProductInUseException extends RuntimeException {
    public ProductInUseException() {
        super("El producto está asignado a un carril o tiene ventas; desactívalo en lugar de borrarlo");
    }
}
