package com.pey.api.features.dashboard.infrastructure.adapters;

import com.pey.api.features.dashboard.domain.entities.DailySales;
import com.pey.api.features.dashboard.domain.entities.ProductSales;
import com.pey.api.features.dashboard.domain.entities.SaleDetail;

import java.math.BigDecimal;

public final class SalesReportMapper {

    private SalesReportMapper() {
    }

    public static DailySales toDomain(DailySalesView view) {
        return DailySales.builder()
                .machineId(view.getMachineId())
                .date(view.getSaleDate())
                .attempts(count(view.getAttempts()))
                .paidCount(count(view.getPaidCount()))
                .revenue(money(view.getRevenue()))
                .deliveredCount(count(view.getDeliveredCount()))
                .deliveryFailedCount(count(view.getDeliveryFailedCount()))
                .expiredCount(count(view.getExpiredCount()))
                .paidAfterExpiryCount(count(view.getPaidAfterExpiryCount()))
                .pendingRefundCount(count(view.getPendingRefundCount()))
                .pendingRefundAmount(money(view.getPendingRefundAmount()))
                .refundedCount(count(view.getRefundedCount()))
                .refundedAmount(money(view.getRefundedAmount()))
                .build();
    }

    public static ProductSales toDomain(ProductSalesView view) {
        return ProductSales.builder()
                .productId(view.getProductId())
                .productName(view.getProductName())
                .unitsSold(count(view.getUnitsSold()))
                .revenue(money(view.getRevenue()))
                .build();
    }

    public static SaleDetail toDomain(SaleDetailView view) {
        return SaleDetail.builder()
                .saleId(view.getSaleId())
                .machineId(view.getMachineId())
                .laneNumber(view.getLaneNumber())
                .productName(view.getProductName())
                .amount(view.getAmount())
                .status(view.getStatus())
                .createdAt(view.getCreatedAt())
                .paidAt(view.getPaidAt())
                .closedAt(view.getClosedAt())
                .transactionId(view.getTransactionId())
                .peyPaidAt(view.getPeyPaidAt())
                .refundedAt(view.getRefundedAt())
                .pendingRefundCount(count(view.getPendingRefundCount()))
                .secondsPaidToDelivered(view.getSecondsPaidToDelivered())
                .build();
    }

    private static long count(Long value) {
        return value == null ? 0L : value;
    }

    private static BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
