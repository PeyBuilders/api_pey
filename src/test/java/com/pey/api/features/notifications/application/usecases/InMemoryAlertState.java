package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.StockLevel;
import com.pey.api.features.notifications.domain.repositories.AlertStateRepository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InMemoryAlertState implements AlertStateRepository {

    private final Map<Long, StockLevel> levels = new HashMap<>();
    private final Set<Long> refunds = new HashSet<>();

    @Override
    public Map<Long, StockLevel> findLaneLevels() {
        return new HashMap<>(levels);
    }

    @Override
    public void saveLaneLevels(Map<Long, StockLevel> newLevels) {
        levels.putAll(newLevels);
    }

    @Override
    public Set<Long> findNotifiedRefunds() {
        return new HashSet<>(refunds);
    }

    @Override
    public void markRefundNotified(Long paymentId) {
        refunds.add(paymentId);
    }
}
