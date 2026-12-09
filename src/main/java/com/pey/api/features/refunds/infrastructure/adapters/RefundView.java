package com.pey.api.features.refunds.infrastructure.adapters;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface RefundView {
    Long getPaymentId();

    Long getSaleId();

    Long getMachineId();

    Long getOwnerId();

    Integer getLaneNumber();

    String getSaleStatus();

    String getOutcome();

    BigDecimal getAmount();

    BigDecimal getAmountTotal();

    String getTransactionId();

    String getTrackingKey();

    LocalDateTime getPaidAt();

    LocalDateTime getRefundedAt();

    String getRefundReference();

    String getRefundStatus();
}
