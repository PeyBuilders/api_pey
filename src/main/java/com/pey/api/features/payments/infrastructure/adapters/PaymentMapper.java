package com.pey.api.features.payments.infrastructure.adapters;

import com.pey.api.features.payments.domain.entities.Payment;

public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static PaymentJpaEntity toEntity(Payment payment) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(payment.getId());
        entity.setFromWalletId(payment.getFromWalletId());
        entity.setToWalletId(payment.getToWalletId());
        entity.setAmount(payment.getAmount());
        entity.setConcept(payment.getConcept());
        entity.setStatus(payment.getStatus());
        entity.setCreatedAt(payment.getCreatedAt());
        return entity;
    }

    public static Payment toDomain(PaymentJpaEntity entity) {
        return Payment.builder()
                .id(entity.getId())
                .fromWalletId(entity.getFromWalletId())
                .toWalletId(entity.getToWalletId())
                .amount(entity.getAmount())
                .concept(entity.getConcept())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
