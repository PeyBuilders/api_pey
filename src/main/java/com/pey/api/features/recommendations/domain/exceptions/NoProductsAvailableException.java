package com.pey.api.features.recommendations.domain.exceptions;

public class NoProductsAvailableException extends RuntimeException {
    public NoProductsAvailableException() {
        super("La máquina no tiene productos disponibles para recomendar");
    }
}
