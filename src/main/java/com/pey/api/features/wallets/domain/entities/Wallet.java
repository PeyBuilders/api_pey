package com.pey.api.features.wallets.domain.entities;

import com.pey.api.features.wallets.domain.exceptions.InsufficientFundsException;
import com.pey.api.features.wallets.domain.exceptions.WalletNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Wallet {

    private Long id;
    private Long userId;
    private BigDecimal balance;
    private String currency;
    private LocalDateTime createdAt;

    public boolean isOwnedBy(Long ownerId) {
        return userId.equals(ownerId);
    }

    public void ensureOwnedBy(Long ownerId) {
        if (!isOwnedBy(ownerId)) {
            throw new WalletNotFoundException();
        }
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        balance = balance.subtract(amount);
    }
}
