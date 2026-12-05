package com.pey.api.features.payments.application.dto.response;

import com.pey.api.features.payments.domain.entities.Payment;
import com.pey.api.features.payments.domain.entities.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, Long fromWalletId, Long toWalletId, BigDecimal amount,
                              String concept, PaymentStatus status, LocalDateTime createdAt) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getFromWalletId(), p.getToWalletId(), p.getAmount(),
                p.getConcept(), p.getStatus(), p.getCreatedAt());
    }
}
