package com.pey.api.features.sales.infrastructure.adapters;

import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.entities.SaleStatus;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
import com.pey.api.features.sales.domain.repositories.MachineSaleLock;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Objects;

@RequiredArgsConstructor
public class MySQLSalesRepository implements SaleRepository, CodiChargeRepository, MachineSaleLock {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void lock(Long machineId) {
        jdbcTemplate.queryForObject("SELECT id FROM machines WHERE id = ? FOR UPDATE", Long.class, machineId);
    }

    @Override
    public boolean existsActiveByMachineId(Long machineId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                    FROM sales s
                    INNER JOIN lanes l ON l.id = s.lane_id
                    WHERE l.machine_id = ?
                      AND s.status IN ('CREATED', 'QR_SHOWN', 'PAID')
                )
                """, Boolean.class, machineId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Sale save(Sale sale) {
        if (sale.id() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO sales (lane_id, product_id, amount, status) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                statement.setLong(1, sale.laneId());
                statement.setLong(2, sale.productId());
                statement.setBigDecimal(3, sale.amount());
                statement.setString(4, sale.status().name());
                return statement;
            }, keyHolder);
            return sale.withId(Objects.requireNonNull(keyHolder.getKey()).longValue());
        }

        jdbcTemplate.update("""
                UPDATE sales
                SET status = ?, qr_shown_at = ?
                WHERE id = ?
                """, sale.status().name(), sale.qrShownAt() == null ? null : Timestamp.valueOf(sale.qrShownAt()),
                sale.id());
        return sale;
    }

    @Override
    public CodiCharge save(CodiCharge charge) {
        jdbcTemplate.update("""
                INSERT INTO codi_charges (sale_id, external_id, qr_content, expires_at)
                VALUES (?, ?, ?, ?)
                """, charge.saleId(), charge.externalId(), charge.qrContent(), Timestamp.valueOf(charge.expiresAt()));
        return charge;
    }
}
