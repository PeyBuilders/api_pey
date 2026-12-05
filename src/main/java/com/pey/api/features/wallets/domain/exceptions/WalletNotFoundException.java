package com.pey.api.features.wallets.domain.exceptions;

public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException() {
        super("Wallet no encontrada");
    }
}
