package com.pey.api.features.dashboard.application.services;

import com.pey.api.features.dashboard.domain.entities.MachineRole;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class MachineAccess {

    private final MachineRepository machineRepository;
    private final MachineViewerRepository viewerRepository;

    public MachineRole ensureCanView(Long userId, Long machineId) {
        Machine machine = find(machineId);
        if (machine.isOwnedBy(userId)) {
            return MachineRole.OWNER;
        }
        if (viewerRepository.exists(machineId, userId)) {
            return MachineRole.VIEWER;
        }
        throw new MachineNotFoundException();
    }

    public Machine ensureOwner(Long userId, Long machineId) {
        Machine machine = find(machineId);
        machine.ensureOwnedBy(userId);
        return machine;
    }

    private Machine find(Long machineId) {
        return machineRepository.findById(machineId).orElseThrow(MachineNotFoundException::new);
    }
}
