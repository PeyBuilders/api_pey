package com.pey.api.features.dashboard.infrastructure.adapters;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface DailySalesView {
    Long getMachineId();

    LocalDate getSaleDate();

    Long getAttempts();

    Long getPaidCount();

    BigDecimal getRevenue();

    Long getDeliveredCount();

    Long getDeliveryFailedCount();

    Long getExpiredCount();

    Long getPaidAfterExpiryCount();

    Long getPendingRefundCount();

    BigDecimal getPendingRefundAmount();

    Long getRefundedCount();

    BigDecimal getRefundedAmount();
}
