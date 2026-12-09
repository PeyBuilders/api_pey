package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;

import java.util.List;
import java.util.Optional;

class LaneRepositoryStub implements LaneRepository {

    private final Lane lane;

    LaneRepositoryStub(Lane lane) {
        this.lane = lane;
    }

    @Override
    public Lane save(Lane lane) {
        return lane;
    }

    @Override
    public Optional<Lane> findById(Long id) {
        return Optional.of(lane);
    }

    @Override
    public Optional<Lane> findByMachineIdAndLaneNumber(Long machineId, int laneNumber) {
        return laneNumber == lane.getLaneNumber() ? Optional.of(lane) : Optional.empty();
    }

    @Override
    public List<Lane> findByMachineId(Long machineId) {
        return List.of(lane);
    }

    @Override
    public boolean existsByMachineIdAndLaneNumber(Long machineId, int laneNumber) {
        return laneNumber == lane.getLaneNumber();
    }

    @Override
    public void deleteById(Long id) {
    }
}
