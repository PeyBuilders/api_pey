package com.pey.api.features.transactions.domain.entities;

import com.pey.api.features.wallets.domain.entities.Wallet;

import java.math.BigDecimal;

public enum TransactionType {

    DEPOSIT {
        @Override
        public void applyTo(Wallet wallet, BigDecimal amount) {
            wallet.deposit(amount);
        }
    },

    WITHDRAWAL {
        @Override
        public void applyTo(Wallet wallet, BigDecimal amount) {
            wallet.withdraw(amount);
        }
    };

    public abstract void applyTo(Wallet wallet, BigDecimal amount);
}
