package com.pey.api.features.refunds.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefundJpaRepository extends JpaRepository<RefundJpaEntity, Long> {

    @Query(value = "SELECT r.payment_id AS paymentId, r.sale_id AS saleId, r.machine_id AS machineId, "
            + "m.user_id AS ownerId, r.lane_number AS laneNumber, r.sale_status AS saleStatus, "
            + "r.outcome AS outcome, r.amount AS amount, r.amount_total AS amountTotal, "
            + "r.transaction_id AS transactionId, r.tracking_key AS trackingKey, r.paid_at AS paidAt, "
            + "r.refunded_at AS refundedAt, r.refund_reference AS refundReference, "
            + "r.refund_status AS refundStatus "
            + "FROM v_refunds r JOIN machines m ON m.id = r.machine_id "
            + "WHERE m.user_id = :userId AND (:status IS NULL OR r.refund_status = :status) "
            + "ORDER BY r.paid_at DESC", nativeQuery = true)
    List<RefundView> findByOwner(@Param("userId") Long userId, @Param("status") String status);

    @Query(value = "SELECT cp.id AS paymentId, s.id AS saleId, l.machine_id AS machineId, "
            + "m.user_id AS ownerId, l.lane_number AS laneNumber, s.status AS saleStatus, "
            + "cp.outcome AS outcome, cp.amount AS amount, cp.amount_total AS amountTotal, "
            + "cp.transaction_id AS transactionId, cp.tracking_key AS trackingKey, cp.paid_at AS paidAt, "
            + "cp.refunded_at AS refundedAt, cp.refund_reference AS refundReference, "
            + "CASE WHEN cp.refunded_at IS NOT NULL THEN 'DONE' "
            + "WHEN cp.outcome IN ('LATE','DUPLICATE','AMOUNT_MISMATCH') THEN 'PENDING' "
            + "ELSE 'REVIEW' END AS refundStatus "
            + "FROM codi_payments cp "
            + "JOIN codi_charges c ON c.id = cp.codi_charge_id "
            + "JOIN sales s ON s.id = c.sale_id "
            + "JOIN lanes l ON l.id = s.lane_id "
            + "JOIN machines m ON m.id = l.machine_id "
            + "WHERE cp.id = :paymentId FOR UPDATE", nativeQuery = true)
    Optional<RefundView> findByPaymentIdForUpdate(@Param("paymentId") Long paymentId);

    @Modifying
    @Query(value = "UPDATE codi_payments SET refunded_at = :refundedAt, refund_reference = :reference "
            + "WHERE id = :paymentId AND refunded_at IS NULL", nativeQuery = true)
    int markRefunded(@Param("paymentId") Long paymentId, @Param("refundedAt") LocalDateTime refundedAt,
                     @Param("reference") String reference);
}
