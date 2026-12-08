package com.pey.api.features.machines.domain.repositories;

import com.pey.api.features.machines.domain.entities.MachineEvent;

import java.util.List;

public interface MachineEventRepository {
    MachineEvent save(MachineEvent event);

    List<MachineEvent> findLatest(Long machineId, int limit);
}
