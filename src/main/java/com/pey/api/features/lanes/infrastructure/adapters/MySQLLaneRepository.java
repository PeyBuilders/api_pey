package com.pey.api.features.lanes.infrastructure.adapters;

import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.LaneInUseException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class MySQLLaneRepository implements LaneRepository {

    private final LaneJpaRepository jpaRepository;

    @Override
    public Lane save(Lane lane) {
        return LaneMapper.toDomain(jpaRepository.save(LaneMapper.toEntity(lane)));
    }

    @Override
    public Optional<Lane> findById(Long id) {
        return jpaRepository.findById(id).map(LaneMapper::toDomain);
    }

    @Override
    public Optional<Lane> findByMachineIdAndLaneNumber(Long machineId, int laneNumber) {
        return jpaRepository.findByMachineIdAndLaneNumber(machineId, laneNumber).map(LaneMapper::toDomain);
    }

    @Override
    public List<Lane> findByMachineId(Long machineId) {
        return jpaRepository.findByMachineIdOrderByLaneNumberAsc(machineId).stream().map(LaneMapper::toDomain).toList();
    }

    @Override
    public boolean existsByMachineIdAndLaneNumber(Long machineId, int laneNumber) {
        return jpaRepository.existsByMachineIdAndLaneNumber(machineId, laneNumber);
    }

    @Override
    public void deleteById(Long id) {
        try {
            jpaRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new LaneInUseException();
        }
    }
}
