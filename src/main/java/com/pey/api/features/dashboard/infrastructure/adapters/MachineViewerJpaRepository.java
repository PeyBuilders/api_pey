package com.pey.api.features.dashboard.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MachineViewerJpaRepository extends JpaRepository<MachineViewerJpaEntity, MachineViewerJpaId> {

    boolean existsByMachineIdAndUserId(Long machineId, Long userId);

    List<MachineViewerJpaEntity> findByMachineIdOrderByCreatedAtAsc(Long machineId);

    List<MachineViewerJpaEntity> findByUserIdOrderByCreatedAtAsc(Long userId);
}
