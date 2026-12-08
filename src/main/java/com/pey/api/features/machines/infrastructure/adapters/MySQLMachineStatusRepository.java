package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.MachineStatus;
import com.pey.api.features.machines.domain.repositories.MachineStatusRepository;
import lombok.RequiredArgsConstructor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLMachineStatusRepository implements MachineStatusRepository {

    private final MachineStatusJpaRepository jpaRepository;

    @Override
    public MachineStatus save(MachineStatus status) {
        return MachineStatusMapper.toDomain(jpaRepository.save(MachineStatusMapper.toEntity(status)));
    }

    @Override
    public Optional<MachineStatus> findByMachineId(Long machineId) {
        return jpaRepository.findById(machineId).map(MachineStatusMapper::toDomain);
    }

    @Override
    public List<MachineStatus> findByMachineIds(Collection<Long> machineIds) {
        return jpaRepository.findAllById(machineIds).stream().map(MachineStatusMapper::toDomain).toList();
    }
}
