package com.pey.api.features.lanes.application.usecases;

import com.pey.api.features.lanes.application.dto.request.UpdateLaneRequest;
import com.pey.api.features.lanes.application.dto.response.LaneResponse;
import com.pey.api.features.lanes.application.services.LaneResponder;
import com.pey.api.features.lanes.application.services.OwnedLaneFinder;
import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateLane {

    private final OwnedLaneFinder finder;
    private final LaneRepository laneRepository;
    private final LaneResponder responder;

    public LaneResponse execute(Long userId, Long machineId, Long laneId, UpdateLaneRequest request) {
        Lane lane = finder.lane(userId, machineId, laneId);
        lane.configure(request.capacity(), request.lowStockThreshold());
        return responder.one(laneRepository.save(lane));
    }
}
