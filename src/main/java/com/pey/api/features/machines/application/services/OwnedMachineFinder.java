package com.pey.api.features.machines.application.services;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OwnedMachineFinder {

    private final MachineRepository machineRepository;

    public Machine find(Long userId, Long machineId) {
        Machine machine = machineRepository.findById(machineId).orElseThrow(MachineNotFoundException::new);
        machine.ensureOwnedBy(userId);
        return machine;
    }
}
