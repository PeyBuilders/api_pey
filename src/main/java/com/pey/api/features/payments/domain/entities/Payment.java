package com.pey.api.features.payments.domain.entities;

import com.pey.api.features.payments.domain.exceptions.PaymentAlreadyRefundedException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Payment {

    private Long id;
    private Long fromWalletId;
    private Long toWalletId;
    private BigDecimal amount;
    private String concept;
    private PaymentStatus status;
    private LocalDateTime createdAt;

    public void refund() {
        if (status == PaymentStatus.REFUNDED) {
            throw new PaymentAlreadyRefundedException();
        }
        status = PaymentStatus.REFUNDED;
    }
}
