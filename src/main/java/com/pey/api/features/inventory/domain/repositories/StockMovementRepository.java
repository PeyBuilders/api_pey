package com.pey.api.features.inventory.domain.repositories;

import com.pey.api.features.inventory.domain.entities.StockMovement;

import java.util.List;

public interface StockMovementRepository {
    StockMovement save(StockMovement movement);

    List<StockMovement> findLatestByLaneId(Long laneId, int limit);
}
