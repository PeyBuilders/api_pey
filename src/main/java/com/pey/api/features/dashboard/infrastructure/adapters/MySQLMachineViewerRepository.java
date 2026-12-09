package com.pey.api.features.dashboard.infrastructure.adapters;

import com.pey.api.features.dashboard.domain.entities.MachineViewer;
import com.pey.api.features.dashboard.domain.repositories.MachineViewerRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class MySQLMachineViewerRepository implements MachineViewerRepository {

    private final MachineViewerJpaRepository jpaRepository;

    @Override
    public MachineViewer save(MachineViewer viewer) {
        return MachineViewerMapper.toDomain(jpaRepository.save(MachineViewerMapper.toEntity(viewer)));
    }

    @Override
    public boolean exists(Long machineId, Long userId) {
        return jpaRepository.existsByMachineIdAndUserId(machineId, userId);
    }

    @Override
    public void delete(Long machineId, Long userId) {
        jpaRepository.deleteById(new MachineViewerJpaId(machineId, userId));
    }

    @Override
    public List<MachineViewer> findByMachineId(Long machineId) {
        return jpaRepository.findByMachineIdOrderByCreatedAtAsc(machineId).stream()
                .map(MachineViewerMapper::toDomain)
                .toList();
    }

    @Override
    public List<Long> findMachineIdsByUserId(Long userId) {
        return jpaRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(MachineViewerJpaEntity::getMachineId)
                .toList();
    }
}
