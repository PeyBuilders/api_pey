package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.PendingMachineSale;
import com.pey.api.features.machines.domain.entities.SaleDeliveryConfirmation;
import com.pey.api.features.machines.domain.repositories.MachineSaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLMachineSaleRepository implements MachineSaleRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Optional<PendingMachineSale> findPendingByMachineId(Long machineId) {
        List<PendingMachineSale> sales = jdbcTemplate.query("""
                SELECT s.id, l.lane_number, s.status
                FROM sales s
                INNER JOIN lanes l ON l.id = s.lane_id
                WHERE l.machine_id = ?
                  AND s.status = 'PAID'
                ORDER BY s.paid_at ASC, s.id ASC
                LIMIT 1
                """, (rs, rowNum) -> new PendingMachineSale(
                rs.getLong("id"),
                rs.getInt("lane_number"),
                rs.getString("status")
        ), machineId);
        return sales.stream().findFirst();
    }

    @Override
    public SaleDeliveryConfirmation confirmDelivery(
            Long machineId,
            Long saleId,
            boolean delivered,
            LocalDateTime confirmedAt
    ) {
        String nextStatus = delivered ? "DELIVERED" : "DELIVERY_FAILED";
        int updated = jdbcTemplate.update("""
                UPDATE sales s
                INNER JOIN lanes l ON l.id = s.lane_id
                SET s.status = ?, s.closed_at = ?
                WHERE s.id = ?
                  AND l.machine_id = ?
                  AND s.status = 'PAID'
                """, nextStatus, Timestamp.valueOf(confirmedAt), saleId, machineId);
        if (updated == 1) {
            return SaleDeliveryConfirmation.CONFIRMED;
        }

        List<String> statuses = jdbcTemplate.query("""
                SELECT s.status
                FROM sales s
                INNER JOIN lanes l ON l.id = s.lane_id
                WHERE s.id = ?
                  AND l.machine_id = ?
                """, (rs, rowNum) -> rs.getString("status"), saleId, machineId);
        if (statuses.size() == 1 && nextStatus.equals(statuses.getFirst())) {
            return SaleDeliveryConfirmation.ALREADY_CONFIRMED;
        }
        return SaleDeliveryConfirmation.NOT_AVAILABLE;
    }
}
