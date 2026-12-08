package com.pey.api.features.lanes.application.usecases;

import com.pey.api.features.lanes.application.services.OwnedLaneFinder;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteLane {

    private final OwnedLaneFinder finder;
    private final LaneRepository laneRepository;

    public void execute(Long userId, Long machineId, Long laneId) {
        laneRepository.deleteById(finder.lane(userId, machineId, laneId).getId());
    }
}
