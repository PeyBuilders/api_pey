package com.pey.api.features.dashboard.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MachineViewerJpaRepository extends JpaRepository<MachineViewerJpaEntity, MachineViewerJpaId> {

    boolean existsByMachineIdAndUserId(Long machineId, Long userId);

    List<MachineViewerJpaEntity> findByMachineIdOrderByCreatedAtAsc(Long machineId);

    List<MachineViewerJpaEntity> findByUserIdOrderByCreatedAtAsc(Long userId);

    @Query(value = "SELECT machine_id AS machineId, sale_date AS saleDate, attempts, paid_count AS paidCount, "
            + "revenue, delivered_count AS deliveredCount, delivery_failed_count AS deliveryFailedCount, "
            + "expired_count AS expiredCount, paid_after_expiry_count AS paidAfterExpiryCount, "
            + "pending_refund_count AS pendingRefundCount, pending_refund_amount AS pendingRefundAmount, "
            + "refunded_count AS refundedCount, refunded_amount AS refundedAmount "
            + "FROM v_daily_sales WHERE machine_id = :machineId AND sale_date BETWEEN :fromDate AND :toDate "
            + "ORDER BY sale_date DESC", nativeQuery = true)
    List<DailySalesView> findDailySales(@Param("machineId") Long machineId, @Param("fromDate") LocalDate fromDate,
                                        @Param("toDate") LocalDate toDate);

    @Query(value = "SELECT product_id AS productId, product_name AS productName, units_sold AS unitsSold, revenue "
            + "FROM v_product_sales WHERE machine_id = :machineId "
            + "ORDER BY units_sold DESC, product_name", nativeQuery = true)
    List<ProductSalesView> findProductSales(@Param("machineId") Long machineId);

    @Query(value = "SELECT sale_id AS saleId, machine_id AS machineId, lane_number AS laneNumber, "
            + "product_name AS productName, amount, status, created_at AS createdAt, paid_at AS paidAt, "
            + "closed_at AS closedAt, transaction_id AS transactionId, pey_paid_at AS peyPaidAt, "
            + "refunded_at AS refundedAt, pending_refund_count AS pendingRefundCount, "
            + "seconds_paid_to_delivered AS secondsPaidToDelivered "
            + "FROM v_sales_detail WHERE machine_id = :machineId "
            + "ORDER BY created_at DESC LIMIT :limit", nativeQuery = true)
    List<SaleDetailView> findSalesDetail(@Param("machineId") Long machineId, @Param("limit") int limit);
}
