package com.pey.api.features.inventory.application.services;

import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OwnedLaneChecker {

    private final MachineRepository machineRepository;
    private final LaneRepository laneRepository;

    public void machine(Long userId, Long machineId) {
        Machine machine = machineRepository.findById(machineId).orElseThrow(MachineNotFoundException::new);
        machine.ensureOwnedBy(userId);
    }

    public Lane lane(Long userId, Long machineId, Long laneId) {
        machine(userId, machineId);
        Lane lane = laneRepository.findById(laneId).orElseThrow(LaneNotFoundException::new);
        lane.ensureBelongsTo(machineId);
        return lane;
    }
}
