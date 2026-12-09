package com.pey.api.features.notifications.domain.repositories;

import com.pey.api.features.notifications.domain.entities.StockLevel;

import java.util.Map;
import java.util.Set;

public interface AlertStateRepository {
    Map<Long, StockLevel> findLaneLevels();

    void saveLaneLevels(Map<Long, StockLevel> levels);

    Set<Long> findNotifiedRefunds();

    void markRefundNotified(Long paymentId);
}
