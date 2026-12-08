package com.pey.api.features.lanes.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LaneJpaRepository extends JpaRepository<LaneJpaEntity, Long> {
    List<LaneJpaEntity> findByMachineIdOrderByLaneNumberAsc(Long machineId);

    Optional<LaneJpaEntity> findByMachineIdAndLaneNumber(Long machineId, int laneNumber);

    boolean existsByMachineIdAndLaneNumber(Long machineId, int laneNumber);
}
