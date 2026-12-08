package com.pey.api.features.machines.infrastructure.adapters;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MachineEventJpaRepository extends JpaRepository<MachineEventJpaEntity, Long> {
    List<MachineEventJpaEntity> findByMachineIdOrderByIdDesc(Long machineId, Pageable pageable);
}
