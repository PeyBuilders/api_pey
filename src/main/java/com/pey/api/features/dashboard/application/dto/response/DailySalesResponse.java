package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.dashboard.domain.entities.DailySales;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailySalesResponse(LocalDate date, long attempts, long paidCount, BigDecimal revenue,
                                 long deliveredCount, long deliveryFailedCount, long expiredCount,
                                 long paidAfterExpiryCount, long pendingRefundCount, BigDecimal pendingRefundAmount,
                                 long refundedCount, BigDecimal refundedAmount) {
    public static DailySalesResponse from(DailySales sales) {
        return new DailySalesResponse(sales.getDate(), sales.getAttempts(), sales.getPaidCount(), sales.getRevenue(),
                sales.getDeliveredCount(), sales.getDeliveryFailedCount(), sales.getExpiredCount(),
                sales.getPaidAfterExpiryCount(), sales.getPendingRefundCount(), sales.getPendingRefundAmount(),
                sales.getRefundedCount(), sales.getRefundedAmount());
    }
}
