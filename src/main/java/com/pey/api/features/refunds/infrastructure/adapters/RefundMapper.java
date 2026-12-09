package com.pey.api.features.refunds.infrastructure.adapters;

import com.pey.api.features.refunds.domain.entities.PaymentOutcome;
import com.pey.api.features.refunds.domain.entities.Refund;
import com.pey.api.features.refunds.domain.entities.RefundStatus;

public final class RefundMapper {

    private RefundMapper() {
    }

    public static Refund toDomain(RefundView view) {
        return Refund.builder()
                .paymentId(view.getPaymentId())
                .saleId(view.getSaleId())
                .machineId(view.getMachineId())
                .ownerId(view.getOwnerId())
                .laneNumber(view.getLaneNumber())
                .saleStatus(view.getSaleStatus())
                .outcome(PaymentOutcome.valueOf(view.getOutcome()))
                .amount(view.getAmount())
                .amountTotal(view.getAmountTotal())
                .transactionId(view.getTransactionId())
                .trackingKey(view.getTrackingKey())
                .paidAt(view.getPaidAt())
                .refundedAt(view.getRefundedAt())
                .refundReference(view.getRefundReference())
                .status(RefundStatus.valueOf(view.getRefundStatus()))
                .build();
    }
}
