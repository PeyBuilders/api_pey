package com.pey.api.features.inventory.application.usecases;

import com.pey.api.features.inventory.application.dto.response.LaneStockResponse;
import com.pey.api.features.inventory.application.services.OwnedLaneChecker;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMachineStock {

    private final OwnedLaneChecker checker;
    private final LaneStockRepository laneStockRepository;

    public List<LaneStockResponse> execute(Long userId, Long machineId) {
        checker.machine(userId, machineId);
        return laneStockRepository.findByMachineId(machineId).stream().map(LaneStockResponse::from).toList();
    }
}
