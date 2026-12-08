package com.pey.api.features.inventory.application.usecases;

import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.inventory.application.dto.request.RecordStockMovementRequest;
import com.pey.api.features.inventory.application.dto.response.LaneStockResponse;
import com.pey.api.features.inventory.application.services.OwnedLaneChecker;
import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.entities.StockMovement;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import com.pey.api.features.inventory.domain.repositories.StockMovementRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RecordStockMovement {

    private final OwnedLaneChecker checker;
    private final LaneStockRepository laneStockRepository;
    private final StockMovementRepository movementRepository;

    public LaneStockResponse execute(Long userId, Long machineId, Long laneId, RecordStockMovementRequest request) {
        checker.lane(userId, machineId, laneId);
        LaneStock current = laneStockRepository.findByLaneId(laneId).orElseThrow(LaneNotFoundException::new);

        StockMovement movement = StockMovement.record(laneId, request.type(), request.quantity(), request.reason());
        current.ensureCanApply(movement);
        movementRepository.save(movement);

        return LaneStockResponse.from(laneStockRepository.findByLaneId(laneId).orElseThrow(LaneNotFoundException::new));
    }
}
