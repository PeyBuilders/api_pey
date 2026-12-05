package com.pey.api.features.transactions.infrastructure.adapters;

import com.pey.api.features.transactions.domain.entities.Transaction;

public final class TransactionMapper {

    private TransactionMapper() {
    }

    public static TransactionJpaEntity toEntity(Transaction transaction) {
        TransactionJpaEntity entity = new TransactionJpaEntity();
        entity.setId(transaction.getId());
        entity.setWalletId(transaction.getWalletId());
        entity.setType(transaction.getType());
        entity.setAmount(transaction.getAmount());
        entity.setDescription(transaction.getDescription());
        entity.setCreatedAt(transaction.getCreatedAt());
        return entity;
    }

    public static Transaction toDomain(TransactionJpaEntity entity) {
        return Transaction.builder()
                .id(entity.getId())
                .walletId(entity.getWalletId())
                .type(entity.getType())
                .amount(entity.getAmount())
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
