package com.pey.api.features.machines.infrastructure.adapters;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MachineJpaRepository extends JpaRepository<MachineJpaEntity, Long> {
    Optional<MachineJpaEntity> findByApiKeyHash(String apiKeyHash);

    List<MachineJpaEntity> findByUserIdOrderByIdAsc(Long userId);

    boolean existsByUserIdAndName(Long userId, String name);
}
