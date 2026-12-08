package com.pey.api.features.machines.infrastructure.adapters;

import com.pey.api.features.machines.domain.entities.MachineEvent;
import com.pey.api.features.machines.domain.repositories.MachineEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@RequiredArgsConstructor
public class MySQLMachineEventRepository implements MachineEventRepository {

    private final MachineEventJpaRepository jpaRepository;

    @Override
    public MachineEvent save(MachineEvent event) {
        return MachineEventMapper.toDomain(jpaRepository.save(MachineEventMapper.toEntity(event)));
    }

    @Override
    public List<MachineEvent> findLatest(Long machineId, int limit) {
        return jpaRepository.findByMachineIdOrderByIdDesc(machineId, PageRequest.of(0, limit)).stream()
                .map(MachineEventMapper::toDomain)
                .toList();
    }
}
