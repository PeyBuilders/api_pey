package com.pey.api.features.dashboard.application.usecases;

import com.pey.api.features.dashboard.application.dto.response.DashboardStockResponse;
import com.pey.api.features.dashboard.application.services.MachineAccess;
import com.pey.api.features.inventory.domain.repositories.LaneStockRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetDashboardStock {

    private final MachineAccess machineAccess;
    private final LaneStockRepository laneStockRepository;

    public List<DashboardStockResponse> execute(Long userId, Long machineId) {
        machineAccess.ensureCanView(userId, machineId);
        return laneStockRepository.findByMachineId(machineId).stream().map(DashboardStockResponse::from).toList();
    }
}
