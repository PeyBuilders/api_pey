package com.pey.api.features.sales_expiration.infrastructure.adapters;

import com.pey.api.features.sales_expiration.domain.repositories.SaleExpirationRepository;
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
}
