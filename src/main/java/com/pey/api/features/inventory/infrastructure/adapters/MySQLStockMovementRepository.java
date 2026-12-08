package com.pey.api.features.inventory.infrastructure.adapters;

import com.pey.api.features.inventory.domain.entities.StockMovement;
import com.pey.api.features.inventory.domain.repositories.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@RequiredArgsConstructor
public class MySQLStockMovementRepository implements StockMovementRepository {

    private final StockMovementJpaRepository jpaRepository;

    @Override
    public StockMovement save(StockMovement movement) {
        return StockMovementMapper.toDomain(jpaRepository.save(StockMovementMapper.toEntity(movement)));
    }

    @Override
    public List<StockMovement> findLatestByLaneId(Long laneId, int limit) {
        return jpaRepository.findByLaneIdOrderByIdDesc(laneId, PageRequest.of(0, limit)).stream()
                .map(StockMovementMapper::toDomain)
                .toList();
    }
}
