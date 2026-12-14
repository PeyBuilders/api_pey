package com.pey.api.features.sales.infrastructure.adapters;

import com.pey.api.features.sales.domain.entities.SaleStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import com.pey.api.features.sales.domain.entities.Sale;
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
public class MySQLSaleRepository implements SaleRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String SELECT_SALE = """
            SELECT s.id, s.lane_id, s.product_id, s.amount, s.status,
                   s.qr_shown_at, s.paid_at, s.closed_at, s.created_at
            FROM sales s
            INNER JOIN lanes l ON l.id = s.lane_id
            """;

    @Override
    public Optional<Sale> findActiveByMachineId(Long machineId) {
        return jdbcTemplate.query(
                SELECT_SALE + "WHERE l.machine_id = ? AND s.status IN ('CREATED', 'QR_SHOWN', 'PAID') LIMIT 1",
                this::toSale, machineId).stream().findFirst();
    }

    @Override
    public Optional<Sale> findByIdAndMachineId(Long saleId, Long machineId) {
        return jdbcTemplate.query(SELECT_SALE + "WHERE s.id = ? AND l.machine_id = ?", this::toSale, saleId, machineId)
                .stream().findFirst();
    }

    @Override
    public void discardCreated(Long saleId) {
        jdbcTemplate.update("DELETE FROM sales WHERE id = ? AND status = 'CREATED'", saleId);
    }

    @Override
    public void cancelUnpaid(Long saleId, LocalDateTime cancelledAt) {
        jdbcTemplate.update("""
                UPDATE sales
                SET status = 'CANCELLED', qr_shown_at = COALESCE(qr_shown_at, ?), closed_at = ?
                WHERE id = ?
                  AND status IN ('CREATED', 'QR_SHOWN')
                """, Timestamp.valueOf(cancelledAt), Timestamp.valueOf(cancelledAt), saleId);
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

    private Sale toSale(ResultSet rs, int rowNum) throws SQLException {
        return new Sale(
                rs.getLong("id"),
                rs.getLong("lane_id"),
                rs.getLong("product_id"),
                rs.getBigDecimal("amount"),
                SaleStatus.valueOf(rs.getString("status")),
                time(rs, "qr_shown_at"),
                time(rs, "paid_at"),
                time(rs, "closed_at"),
                time(rs, "created_at"));
    }

    private LocalDateTime time(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toLocalDateTime();
    }
}
