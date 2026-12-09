package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.request.UpdateMachineRequest;
import com.pey.api.features.machines.application.dto.response.MachineResponse;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.application.services.OwnedMachineFinder;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNameTakenException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateMachine {

    private final OwnedMachineFinder finder;
    private final MachineRepository machineRepository;
    private final MachineResponder responder;

    public MachineResponse execute(Long userId, Long machineId, UpdateMachineRequest request) {
        Machine machine = finder.find(userId, machineId);
        String name = request.name().trim();
        if (!machine.getName().equals(name) && machineRepository.existsByUserIdAndName(userId, name)) {
            throw new MachineNameTakenException();
        }
        machine.rename(name, request.locationName());
        machine.locate(request.latitude(), request.longitude());
        return responder.one(machineRepository.save(machine));
    }
}
