package com.pey.api.features.machines.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MachineStatusJpaRepository extends JpaRepository<MachineStatusJpaEntity, Long> {
}
