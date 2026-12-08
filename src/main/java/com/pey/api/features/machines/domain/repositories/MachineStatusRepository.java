package com.pey.api.features.machines.domain.repositories;

import com.pey.api.features.machines.domain.entities.MachineStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MachineStatusRepository {
    MachineStatus save(MachineStatus status);

    Optional<MachineStatus> findByMachineId(Long machineId);

    List<MachineStatus> findByMachineIds(Collection<Long> machineIds);
}
