package com.pey.api.features.lanes.application.usecases;

import com.pey.api.features.lanes.application.dto.request.CreateLaneRequest;
import com.pey.api.features.lanes.application.dto.response.LaneResponse;
import com.pey.api.features.lanes.application.services.LaneResponder;
import com.pey.api.features.lanes.application.services.OwnedLaneFinder;
import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.LaneNumberTakenException;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateLane {

    private static final int DEFAULT_CAPACITY = 10;
    private static final int DEFAULT_THRESHOLD = 2;

    private final OwnedLaneFinder finder;
    private final LaneRepository laneRepository;
    private final LaneResponder responder;

    public LaneResponse execute(Long userId, Long machineId, CreateLaneRequest request) {
        finder.machine(userId, machineId);
        if (laneRepository.existsByMachineIdAndLaneNumber(machineId, request.laneNumber())) {
            throw new LaneNumberTakenException();
        }
        Lane lane = Lane.create(machineId, request.laneNumber(),
                request.capacity() == null ? DEFAULT_CAPACITY : request.capacity(),
                request.lowStockThreshold() == null ? DEFAULT_THRESHOLD : request.lowStockThreshold());
        return responder.one(laneRepository.save(lane));
    }
}
