package com.pey.api.features.wallets.domain.exceptions;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException() {
        super("Saldo insuficiente");
    }
}
