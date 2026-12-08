package com.pey.api.features.machines.domain.repositories;

import com.pey.api.features.machines.domain.entities.Machine;

import java.util.List;
import java.util.Optional;

public interface MachineRepository {
    Machine save(Machine machine);

    Optional<Machine> findById(Long id);

    Optional<Machine> findByApiKeyHash(String apiKeyHash);

    List<Machine> findByUserId(Long userId);

    boolean existsByUserIdAndName(Long userId, String name);
}
