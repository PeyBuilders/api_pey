package com.pey.api.features.inventory.infrastructure.adapters;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLLaneStockRepository implements LaneStockRepository {

    private final StockMovementJpaRepository jpaRepository;

    @Override
    public Optional<LaneStock> findByLaneId(Long laneId) {
        return jpaRepository.findLaneStock(laneId).map(LaneStockMapper::toDomain);
    }

    @Override
    public List<LaneStock> findByMachineId(Long machineId) {
        return jpaRepository.findMachineStock(machineId).stream().map(LaneStockMapper::toDomain).toList();
    }
}
