package com.pey.api.features.sales.infrastructure.adapters;

import com.pey.api.features.sales.domain.repositories.SaleExpirationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class MySQLSaleExpirationRepository implements SaleExpirationRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public int expireQrShownBefore(LocalDateTime expirationCutoff, LocalDateTime closedAt) {
        return jdbcTemplate.update("""
                UPDATE sales s
                INNER JOIN codi_charges c ON c.sale_id = s.id
                SET s.status = 'EXPIRED',
                    s.closed_at = ?
                WHERE s.status = 'QR_SHOWN'
                  AND c.expires_at < ?
                """, Timestamp.valueOf(closedAt), Timestamp.valueOf(expirationCutoff));
    }

    @Override
    public int discardCreatedBefore(LocalDateTime createdCutoff) {
        return jdbcTemplate.update("DELETE FROM sales WHERE status = 'CREATED' AND created_at < ?",
                Timestamp.valueOf(createdCutoff));
    }

    @Override
    public int failUndeliveredPaidBefore(LocalDateTime paidCutoff, LocalDateTime closedAt) {
        return jdbcTemplate.update("""
                UPDATE sales
                SET status = 'DELIVERY_FAILED', closed_at = ?, auto_closed = 1
                WHERE status = 'PAID'
                  AND paid_at < ?
                """, Timestamp.valueOf(closedAt), Timestamp.valueOf(paidCutoff));
    }
}
