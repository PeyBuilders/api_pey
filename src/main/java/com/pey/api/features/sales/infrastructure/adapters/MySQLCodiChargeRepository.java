package com.pey.api.features.sales.infrastructure.adapters;

import java.util.Optional;
import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;

@RequiredArgsConstructor
public class MySQLCodiChargeRepository implements CodiChargeRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public CodiCharge save(CodiCharge charge) {
        jdbcTemplate.update("""
                INSERT INTO codi_charges (sale_id, external_id, qr_content, expires_at)
                VALUES (?, ?, ?, ?)
                """, charge.saleId(), charge.externalId(), charge.qrContent(), Timestamp.valueOf(charge.expiresAt()));
        return charge;
    }

    @Override
    public Optional<CodiCharge> findBySaleId(Long saleId) {
        return jdbcTemplate.query(
                "SELECT sale_id, external_id, qr_content, expires_at FROM codi_charges WHERE sale_id = ?",
                (rs, rowNum) -> new CodiCharge(
                        rs.getLong("sale_id"),
                        rs.getString("external_id"),
                        rs.getString("qr_content"),
                        rs.getTimestamp("expires_at").toLocalDateTime()),
                saleId).stream().findFirst();
    }
}
