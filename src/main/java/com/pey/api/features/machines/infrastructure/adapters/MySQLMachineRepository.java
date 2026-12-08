package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLMachineRepository implements MachineRepository {

    private final MachineJpaRepository jpaRepository;

    @Override
    public Machine save(Machine machine) {
        return MachineMapper.toDomain(jpaRepository.save(MachineMapper.toEntity(machine)));
    }

    @Override
    public Optional<Machine> findById(Long id) {
        return jpaRepository.findById(id).map(MachineMapper::toDomain);
    }

    @Override
    public Optional<Machine> findByApiKeyHash(String apiKeyHash) {
        return jpaRepository.findByApiKeyHash(apiKeyHash).map(MachineMapper::toDomain);
    }

    @Override
    public List<Machine> findByUserId(Long userId) {
        return jpaRepository.findByUserIdOrderByIdAsc(userId).stream().map(MachineMapper::toDomain).toList();
    }

    @Override
    public boolean existsByUserIdAndName(Long userId, String name) {
        return jpaRepository.existsByUserIdAndName(userId, name);
    }
}
