package com.pey.api.features.wallets.application.dto.response;

import com.pey.api.features.wallets.domain.entities.Wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletResponse(Long id, Long userId, BigDecimal balance, String currency, LocalDateTime createdAt) {
    public static WalletResponse from(Wallet wallet) {
        return new WalletResponse(wallet.getId(), wallet.getUserId(), wallet.getBalance(),
                wallet.getCurrency(), wallet.getCreatedAt());
    }
}
