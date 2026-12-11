package com.pey.api.features.recommendations.infrastructure.adapters;

import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.repositories.CandidateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class MySQLCandidateRepository implements CandidateRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<Candidate> findSellableByMachineId(Long machineId, int hour, LocalDateTime salesSince) {
        Timestamp since = Timestamp.valueOf(salesSince);
        return jdbcTemplate.query("""
                SELECT v.lane_id, v.lane_number, v.product_id, v.product_name, p.description, v.price,
                       (SELECT COUNT(*) FROM sales s JOIN lanes l ON l.id = s.lane_id
                         WHERE l.machine_id = v.machine_id AND s.product_id = v.product_id
                           AND s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')
                           AND s.paid_at >= ? AND HOUR(s.paid_at) = ?) AS sold_this_hour,
                       (SELECT COUNT(*) FROM sales s JOIN lanes l ON l.id = s.lane_id
                         WHERE l.machine_id = v.machine_id AND s.product_id = v.product_id
                           AND s.status IN ('PAID','DELIVERED','DELIVERY_FAILED')
                           AND s.paid_at >= ?) AS sold_total
                FROM v_lane_stock v
                JOIN products p ON p.id = v.product_id
                WHERE v.machine_id = ? AND v.is_enabled = 1 AND v.available > 0 AND p.is_active = 1
                ORDER BY v.lane_number
                """, (rs, rowNum) -> Candidate.builder()
                .laneId(rs.getLong("lane_id"))
                .laneNumber(rs.getInt("lane_number"))
                .productId(rs.getLong("product_id"))
                .productName(rs.getString("product_name"))
                .description(rs.getString("description"))
                .price(rs.getBigDecimal("price"))
                .soldThisHour(rs.getInt("sold_this_hour"))
                .soldTotal(rs.getInt("sold_total"))
                .build(), since, hour, since, machineId);
    }
}
