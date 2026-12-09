package com.pey.api.features.refunds.domain.entities;

import com.pey.api.features.refunds.domain.exceptions.RefundAlreadyDoneException;
import com.pey.api.features.refunds.domain.exceptions.RefundNotAllowedException;
import com.pey.api.features.refunds.domain.exceptions.RefundNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Refund {

    private Long paymentId;
    private Long saleId;
    private Long machineId;
    private Long ownerId;
    private int laneNumber;
    private String saleStatus;
    private PaymentOutcome outcome;
    private BigDecimal amount;
    private BigDecimal amountTotal;
    private String transactionId;
    private String trackingKey;
    private LocalDateTime paidAt;
    private LocalDateTime refundedAt;
    private String refundReference;
    private RefundStatus status;

    public void ensureOwnedBy(Long userId) {
        if (!ownerId.equals(userId)) {
            throw new RefundNotFoundException();
        }
    }

    public void register(String reference, LocalDateTime at) {
        if (refundedAt != null) {
            throw new RefundAlreadyDoneException();
        }
        if (!outcome.canBeRefunded(saleStatus)) {
            throw new RefundNotAllowedException();
        }
        this.refundedAt = at;
        this.refundReference = reference.trim();
        this.status = RefundStatus.DONE;
    }
}
