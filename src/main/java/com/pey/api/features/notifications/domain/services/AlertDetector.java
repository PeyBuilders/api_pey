package com.pey.api.features.notifications.domain.services;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.LaneSnapshot;
import com.pey.api.features.notifications.domain.entities.StockLevel;

import java.util.Optional;

public class AlertDetector {

    public Optional<Alert> laneAlert(LaneSnapshot lane, StockLevel previous) {
        if (previous == null || !lane.getLevel().isWorseThan(previous)) {
            return Optional.empty();
        }
        return Optional.of(Alert.forLane(lane));
    }
}
