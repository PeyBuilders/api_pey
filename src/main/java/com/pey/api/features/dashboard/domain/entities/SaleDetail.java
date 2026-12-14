package com.pey.api.features.dashboard.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SaleDetail {

    private Long saleId;
    private Long machineId;
    private int laneNumber;
    private String productName;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime closedAt;
    private String transactionId;
    private LocalDateTime peyPaidAt;
    private LocalDateTime refundedAt;
    private long pendingRefundCount;
    private BigDecimal secondsPaidToDelivered;

    public SaleDetail withoutPaymentReferences() {
        return toBuilder().transactionId(null).peyPaidAt(null).build();
    }
}
