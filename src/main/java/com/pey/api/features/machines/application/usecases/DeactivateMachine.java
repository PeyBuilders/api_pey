package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.response.MachineResponse;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.application.services.OwnedMachineFinder;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeactivateMachine {

    private final OwnedMachineFinder finder;
    private final MachineRepository machineRepository;
    private final MachineResponder responder;

    public MachineResponse execute(Long userId, Long machineId) {
        Machine machine = finder.find(userId, machineId);
        machine.deactivate();
        return responder.one(machineRepository.save(machine));
    }
}
