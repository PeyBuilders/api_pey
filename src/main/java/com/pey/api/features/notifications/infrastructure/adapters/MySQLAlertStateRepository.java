package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.repositories.AlertStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
public class MySQLAlertStateRepository implements AlertStateRepository {

    private static final String FIND_LEVELS = "SELECT lane_id, stock_status FROM alert_lane_state";
    private static final String SAVE_LEVEL = "INSERT INTO alert_lane_state (lane_id, stock_status) "
            + "VALUES (?, ?) AS incoming ON DUPLICATE KEY UPDATE stock_status = incoming.stock_status";
    private static final String FIND_REFUNDS = "SELECT payment_id FROM alert_refund_notified";
    private static final String MARK_REFUND = "INSERT IGNORE INTO alert_refund_notified (payment_id) VALUES (?)";

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<Long, StockLevel> findLaneLevels() {
        Map<Long, StockLevel> levels = new HashMap<>();
        jdbcTemplate.query(FIND_LEVELS, rs -> {
            levels.put(rs.getLong("lane_id"), StockLevel.valueOf(rs.getString("stock_status")));
        });
        return levels;
    }

    @Override
    public void saveLaneLevels(Map<Long, StockLevel> levels) {
        if (levels.isEmpty()) {
            return;
        }
        jdbcTemplate.batchUpdate(SAVE_LEVEL, levels.entrySet(), levels.size(),
                (ps, entry) -> {
                    ps.setLong(1, entry.getKey());
                    ps.setString(2, entry.getValue().name());
                });
    }

    @Override
    public Set<Long> findNotifiedRefunds() {
        return new HashSet<>(jdbcTemplate.queryForList(FIND_REFUNDS, Long.class));
    }

    @Override
    public void markRefundNotified(Long paymentId) {
        jdbcTemplate.update(MARK_REFUND, paymentId);
    }
}
