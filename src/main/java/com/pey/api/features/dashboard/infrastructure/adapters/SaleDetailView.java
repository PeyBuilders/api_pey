package com.pey.api.features.dashboard.infrastructure.adapters;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface SaleDetailView {
    Long getSaleId();

    Long getMachineId();

    Integer getLaneNumber();

    String getProductName();

    BigDecimal getAmount();

    String getStatus();

    LocalDateTime getCreatedAt();

    LocalDateTime getPaidAt();

    LocalDateTime getClosedAt();

    String getTransactionId();

    LocalDateTime getPeyPaidAt();

    LocalDateTime getRefundedAt();

    Long getPendingRefundCount();

    BigDecimal getSecondsPaidToDelivered();
}
