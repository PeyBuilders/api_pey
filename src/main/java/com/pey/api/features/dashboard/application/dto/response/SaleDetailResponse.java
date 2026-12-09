package com.pey.api.features.dashboard.application.dto.response;

import com.pey.api.features.dashboard.domain.entities.SaleDetail;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaleDetailResponse(Long saleId, int laneNumber, String productName, BigDecimal amount, String status,
                                 LocalDateTime createdAt, LocalDateTime paidAt, LocalDateTime closedAt,
                                 String transactionId, LocalDateTime peyPaidAt, LocalDateTime refundedAt,
                                 long pendingRefundCount, BigDecimal secondsPaidToDelivered) {
    public static SaleDetailResponse from(SaleDetail sale) {
        return new SaleDetailResponse(sale.getSaleId(), sale.getLaneNumber(), sale.getProductName(),
                sale.getAmount(), sale.getStatus(), sale.getCreatedAt(), sale.getPaidAt(), sale.getClosedAt(),
                sale.getTransactionId(), sale.getPeyPaidAt(), sale.getRefundedAt(), sale.getPendingRefundCount(),
                sale.getSecondsPaidToDelivered());
    }
}
