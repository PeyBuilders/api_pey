package com.pey.api.features.machines.domain;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.repositories.MachineRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class InMemoryMachineRepository implements MachineRepository {

    private final List<Machine> machines = new ArrayList<>();

    @Override
    public Machine save(Machine machine) {
        machines.add(machine);
        return machine;
    }

    @Override
    public Optional<Machine> findById(Long id) {
        return machines.stream().filter(m -> id.equals(m.getId())).findFirst();
    }

    @Override
    public Optional<Machine> findByApiKeyHash(String apiKeyHash) {
        return machines.stream().filter(m -> m.getApiKeyHash().equals(apiKeyHash)).findFirst();
    }

    @Override
    public List<Machine> findByUserId(Long userId) {
        return machines.stream().filter(m -> m.isOwnedBy(userId)).toList();
    }

    @Override
    public boolean existsByUserIdAndName(Long userId, String name) {
        return machines.stream().anyMatch(m -> m.isOwnedBy(userId) && m.getName().equals(name));
    }
}
