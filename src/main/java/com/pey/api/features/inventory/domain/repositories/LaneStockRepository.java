package com.pey.api.features.inventory.domain.repositories;

import com.pey.api.features.inventory.domain.entities.LaneStock;

import java.util.List;
import java.util.Optional;

public interface LaneStockRepository {
    Optional<LaneStock> findByLaneId(Long laneId);

    List<LaneStock> findByMachineId(Long machineId);
}
