package com.pey.api.features.products.domain.exceptions;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException() {
        super("Producto no encontrado");
    }
}
