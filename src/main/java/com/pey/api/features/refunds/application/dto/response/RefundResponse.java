package com.pey.api.features.refunds.application.dto.response;

import com.pey.api.features.refunds.domain.entities.PaymentOutcome;
import com.pey.api.features.refunds.domain.entities.Refund;
import com.pey.api.features.refunds.domain.entities.RefundStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundResponse(Long paymentId, Long saleId, Long machineId, int laneNumber, String saleStatus,
                             PaymentOutcome outcome, BigDecimal amount, BigDecimal amountTotal, String transactionId,
                             String trackingKey, LocalDateTime paidAt, LocalDateTime refundedAt,
                             String refundReference, RefundStatus status) {
    public static RefundResponse from(Refund refund) {
        return new RefundResponse(refund.getPaymentId(), refund.getSaleId(), refund.getMachineId(),
                refund.getLaneNumber(), refund.getSaleStatus(), refund.getOutcome(), refund.getAmount(),
                refund.getAmountTotal(), refund.getTransactionId(), refund.getTrackingKey(), refund.getPaidAt(),
                refund.getRefundedAt(), refund.getRefundReference(), refund.getStatus());
    }
}
