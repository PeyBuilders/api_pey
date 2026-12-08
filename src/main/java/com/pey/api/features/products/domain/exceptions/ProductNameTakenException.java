package com.pey.api.features.products.domain.exceptions;

public class ProductNameTakenException extends RuntimeException {
    public ProductNameTakenException() {
        super("Ya tienes un producto con ese nombre");
    }
}
