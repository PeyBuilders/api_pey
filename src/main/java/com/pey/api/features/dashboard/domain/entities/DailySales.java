package com.pey.api.features.dashboard.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DailySales {

    private Long machineId;
    private LocalDate date;
    private long attempts;
    private long paidCount;
    private BigDecimal revenue;
    private long deliveredCount;
    private long deliveryFailedCount;
    private long expiredCount;
    private long paidAfterExpiryCount;
    private long pendingRefundCount;
    private BigDecimal pendingRefundAmount;
    private long refundedCount;
    private BigDecimal refundedAmount;
}
