package com.pey.api.features.lanes.application.usecases;

import com.pey.api.features.lanes.application.dto.response.LaneResponse;
import com.pey.api.features.lanes.application.services.LaneResponder;
import com.pey.api.features.lanes.application.services.OwnedLaneFinder;
import com.pey.api.features.lanes.domain.repositories.LaneRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMachineLanes {

    private final OwnedLaneFinder finder;
    private final LaneRepository laneRepository;
    private final LaneResponder responder;

    public List<LaneResponse> execute(Long userId, Long machineId) {
        finder.machine(userId, machineId);
        return responder.all(laneRepository.findByMachineId(machineId));
    }
}
