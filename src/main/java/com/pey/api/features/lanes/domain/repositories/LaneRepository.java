package com.pey.api.features.lanes.domain.repositories;

import com.pey.api.features.lanes.domain.entities.Lane;

import java.util.List;
import java.util.Optional;

public interface LaneRepository {
    Lane save(Lane lane);

    Optional<Lane> findById(Long id);

    Optional<Lane> findByMachineIdAndLaneNumber(Long machineId, int laneNumber);

    List<Lane> findByMachineId(Long machineId);

    boolean existsByMachineIdAndLaneNumber(Long machineId, int laneNumber);

    void deleteById(Long id);
}
