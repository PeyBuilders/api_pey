package com.pey.api.features.inventory.application.usecases;

import com.pey.api.features.inventory.application.dto.response.StockMovementResponse;
import com.pey.api.features.inventory.application.services.OwnedLaneChecker;
import com.pey.api.features.inventory.domain.repositories.StockMovementRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetLaneMovements {

    private static final int LIMIT = 50;

    private final OwnedLaneChecker checker;
    private final StockMovementRepository movementRepository;

    public List<StockMovementResponse> execute(Long userId, Long machineId, Long laneId) {
        checker.lane(userId, machineId, laneId);
        return movementRepository.findLatestByLaneId(laneId, LIMIT).stream().map(StockMovementResponse::from).toList();
    }
}
