package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.PendingRefund;
import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.repositories.AlertSourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

@RequiredArgsConstructor
public class MySQLAlertSourceRepository implements AlertSourceRepository {

    private static final String LANES = "SELECT v.lane_id, m.user_id, m.name, v.lane_number, v.product_name, "
            + "v.stock, v.stock_status FROM v_lane_stock v JOIN machines m ON m.id = v.machine_id "
            + "WHERE v.is_enabled = 1 AND v.product_id IS NOT NULL AND m.is_active = 1";

    private static final String REFUNDS = "SELECT r.payment_id, m.user_id, m.name, r.lane_number, r.outcome, "
            + "r.amount FROM v_refunds r JOIN machines m ON m.id = r.machine_id "
            + "WHERE r.refund_status = 'PENDING'";

    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<LaneSnapshot> findLaneSnapshots() {
        return jdbcTemplate.query(LANES, (rs, row) -> LaneSnapshot.builder()
                .laneId(rs.getLong("lane_id"))
                .ownerId(rs.getLong("user_id"))
                .machineName(rs.getString("name"))
                .laneNumber(rs.getInt("lane_number"))
                .productName(rs.getString("product_name"))
                .stock(rs.getInt("stock"))
                .level(StockLevel.valueOf(rs.getString("stock_status")))
                .build());
    }

    @Override
    public List<PendingRefund> findPendingRefunds() {
        return jdbcTemplate.query(REFUNDS, (rs, row) -> PendingRefund.builder()
                .paymentId(rs.getLong("payment_id"))
                .ownerId(rs.getLong("user_id"))
                .machineName(rs.getString("name"))
                .laneNumber(rs.getInt("lane_number"))
                .outcome(rs.getString("outcome"))
                .amount(rs.getBigDecimal("amount"))
                .build());
    }
}
