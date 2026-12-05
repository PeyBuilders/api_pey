package com.pey.api.features.transactions.application.dto.response;

import com.pey.api.features.transactions.domain.entities.Transaction;
import com.pey.api.features.transactions.domain.entities.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, Long walletId, TransactionType type, BigDecimal amount,
                                  String description, LocalDateTime createdAt) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getWalletId(), t.getType(), t.getAmount(),
                t.getDescription(), t.getCreatedAt());
    }
}
