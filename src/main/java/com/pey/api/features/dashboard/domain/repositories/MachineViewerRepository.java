package com.pey.api.features.dashboard.domain.repositories;

import com.pey.api.features.dashboard.domain.entities.MachineViewer;

import java.util.List;

public interface MachineViewerRepository {
    MachineViewer save(MachineViewer viewer);

    boolean exists(Long machineId, Long userId);

    void delete(Long machineId, Long userId);

    List<MachineViewer> findByMachineId(Long machineId);

    List<Long> findMachineIdsByUserId(Long userId);
}
