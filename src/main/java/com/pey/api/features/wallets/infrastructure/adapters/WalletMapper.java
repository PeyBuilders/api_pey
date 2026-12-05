package com.pey.api.features.wallets.infrastructure.adapters;

import com.pey.api.features.wallets.domain.entities.Wallet;

public final class WalletMapper {

    private WalletMapper() {
    }

    public static WalletJpaEntity toEntity(Wallet wallet) {
        WalletJpaEntity entity = new WalletJpaEntity();
        entity.setId(wallet.getId());
        entity.setUserId(wallet.getUserId());
        entity.setBalance(wallet.getBalance());
        entity.setCurrency(wallet.getCurrency());
        entity.setCreatedAt(wallet.getCreatedAt());
        return entity;
    }

    public static Wallet toDomain(WalletJpaEntity entity) {
        return Wallet.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .balance(entity.getBalance())
                .currency(entity.getCurrency())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
