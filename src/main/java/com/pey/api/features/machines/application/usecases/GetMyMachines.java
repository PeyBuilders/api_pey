package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.dto.response.MachineResponse;
import com.pey.api.features.machines.application.services.MachineResponder;
import com.pey.api.features.machines.domain.repositories.MachineRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetMyMachines {

    private final MachineRepository machineRepository;
    private final MachineResponder responder;

    public List<MachineResponse> execute(Long userId) {
        return responder.all(machineRepository.findByUserId(userId));
    }
}
