package com.pey.api.features.webhooks.infrastructure.adapters;

import com.pey.api.features.webhooks.domain.entities.PaymentOutcome;
import com.pey.api.features.webhooks.domain.entities.PendingWebhookEvent;
import com.pey.api.features.webhooks.domain.entities.SalePayment;
import com.pey.api.features.webhooks.domain.repositories.PeyWebhookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLPeyWebhookRepository implements PeyWebhookRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public boolean saveReceived(String eventId, long timestamp, String signature, String rawBody) {
        return jdbcTemplate.update("""
                INSERT IGNORE INTO webhook_events
                    (external_event_id, webhook_timestamp, webhook_signature, raw_body, signature_valid,
                     processing_status)
                VALUES (?, ?, ?, ?, 1, 'RECEIVED')
                """, eventId, timestamp, signature, rawBody) == 1;
    }

    @Override
    public void saveRejected(String eventId, long timestamp, String signature, String rawBody) {
        jdbcTemplate.update("""
                INSERT IGNORE INTO webhook_events
                    (external_event_id, webhook_timestamp, webhook_signature, raw_body, signature_valid,
                     processing_status, error_message, processed_at)
                VALUES (NULL, ?, ?, ?, 0, 'REJECTED', 'Firma inválida', NOW(6))
                """, timestamp, signature, rawBody);
    }

    @Override
    public boolean lockEventForProcessing(String eventId) {
        return jdbcTemplate.query("""
                SELECT processing_status FROM webhook_events
                WHERE external_event_id = ? FOR UPDATE
                """, result -> result.next()
                && ("RECEIVED".equals(result.getString("processing_status"))
                    || "ERROR".equals(result.getString("processing_status"))), eventId);
    }

    @Override
    public Optional<Long> findChargeId(String codiQrId) {
        return jdbcTemplate.query("""
                SELECT id FROM codi_charges WHERE external_id = ?
                """, result -> result.next() ? Optional.of(result.getLong("id")) : Optional.empty(), codiQrId);
    }

    @Override
    public void linkEventToCharge(String eventId, Long chargeId) {
        jdbcTemplate.update("""
                UPDATE webhook_events SET codi_charge_id = ? WHERE external_event_id = ?
                """, chargeId, eventId);
    }

    @Override
    public Optional<SalePayment> lockSaleByChargeId(Long chargeId) {
        return jdbcTemplate.query("""
                SELECT s.id, s.amount, s.status, c.expires_at
                FROM sales s
                INNER JOIN codi_charges c ON c.sale_id = s.id
                WHERE c.id = ?
                FOR UPDATE
                """, result -> result.next()
                ? Optional.of(new SalePayment(result.getLong("id"), chargeId,
                    result.getBigDecimal("amount"), result.getString("status"),
                    result.getTimestamp("expires_at").toLocalDateTime()))
                : Optional.empty(), chargeId);
    }

    @Override
    public boolean hasMainPayment(Long chargeId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1 FROM codi_payments
                    WHERE codi_charge_id = ? AND outcome IN ('APPLIED', 'LATE')
                )
                """, Boolean.class, chargeId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean machineHasActiveSale(Long saleId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                    FROM sales s
                    INNER JOIN lanes l ON l.id = s.lane_id
                    INNER JOIN lanes sibling ON sibling.machine_id = l.machine_id
                    INNER JOIN sales active ON active.lane_id = sibling.id
                    WHERE s.id = ?
                      AND active.id <> s.id
                      AND active.status IN ('CREATED', 'QR_SHOWN', 'PAID')
                )
                """, Boolean.class, saleId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean savePayment(Long chargeId, String transactionId, BigDecimal amount, BigDecimal totalAmount,
                               String trackingKey, LocalDateTime paidAt, PaymentOutcome outcome) {
        return jdbcTemplate.update("""
                INSERT IGNORE INTO codi_payments
                    (codi_charge_id, transaction_id, amount, amount_total, tracking_key, paid_at, outcome)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, chargeId, transactionId, amount, totalAmount, trackingKey,
                Timestamp.valueOf(paidAt), outcome.name()) == 1;
    }

    @Override
    public void applyPayment(Long saleId, PaymentOutcome outcome, LocalDateTime paidAt, LocalDateTime closedAt) {
        if (outcome == PaymentOutcome.LATE) {
            jdbcTemplate.update("""
                    UPDATE sales SET status = 'PAID_AFTER_EXPIRY', paid_at = ?, closed_at = ? WHERE id = ?
                    """, Timestamp.valueOf(paidAt), Timestamp.valueOf(closedAt), saleId);
            return;
        }
        jdbcTemplate.update("""
                UPDATE sales SET status = 'PAID', paid_at = ?, closed_at = NULL WHERE id = ?
                """, Timestamp.valueOf(paidAt), saleId);
    }

    @Override
    public void completeEvent(String eventId, String status, String errorMessage) {
        jdbcTemplate.update("""
                UPDATE webhook_events
                SET processing_status = ?, error_message = ?, processed_at = NOW(6)
                WHERE external_event_id = ?
                """, status, errorMessage, eventId);
    }

    @Override
    public void failEvent(String eventId, String errorMessage) {
        jdbcTemplate.update("""
                UPDATE webhook_events
                SET processing_status = 'ERROR', error_message = LEFT(?, 255), processed_at = NOW(6)
                WHERE external_event_id = ?
                """, errorMessage, eventId);
    }

    @Override
    public List<PendingWebhookEvent> findRetryable(int limit) {
        return jdbcTemplate.query("""
                SELECT external_event_id, raw_body FROM webhook_events
                WHERE signature_valid = 1
                  AND external_event_id IS NOT NULL
                  AND received_at > NOW(6) - INTERVAL 24 HOUR
                  AND ((processing_status = 'RECEIVED' AND received_at < NOW(6) - INTERVAL 30 SECOND)
                    OR (processing_status = 'ERROR' AND processed_at < NOW(6) - INTERVAL 60 SECOND))
                ORDER BY id
                LIMIT ?
                """, (result, row) -> new PendingWebhookEvent(result.getString("external_event_id"),
                result.getString("raw_body")), limit);
    }
}
