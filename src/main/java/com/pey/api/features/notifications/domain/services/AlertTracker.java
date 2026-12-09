package com.pey.api.features.notifications.domain.services;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.PendingRefund;
import com.pey.api.features.notifications.domain.entities.StockLevel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AlertTracker {

    private final Map<Long, StockLevel> lastLevels = new HashMap<>();
    private final Set<Long> notifiedRefunds = new HashSet<>();
    private boolean seeded;

    public synchronized List<Alert> detect(List<LaneSnapshot> lanes, List<PendingRefund> refunds) {
        List<Alert> alerts = new ArrayList<>();
        Map<Long, StockLevel> currentLevels = new HashMap<>();
        for (LaneSnapshot lane : lanes) {
            StockLevel previous = lastLevels.get(lane.getLaneId());
            if (seeded && previous != null && lane.getLevel().isWorseThan(previous)) {
                alerts.add(Alert.forLane(lane));
            }
            currentLevels.put(lane.getLaneId(), lane.getLevel());
        }
        Set<Long> currentRefunds = new HashSet<>();
        for (PendingRefund refund : refunds) {
            if (seeded && !notifiedRefunds.contains(refund.getPaymentId())) {
                alerts.add(Alert.forRefund(refund));
            }
            currentRefunds.add(refund.getPaymentId());
        }
        lastLevels.clear();
        lastLevels.putAll(currentLevels);
        notifiedRefunds.clear();
        notifiedRefunds.addAll(currentRefunds);
        seeded = true;
        return alerts;
    }
}
