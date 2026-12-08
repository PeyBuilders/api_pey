package com.pey.api.features.machines.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.application.dto.request.CreateMachineRequest;
import com.pey.api.features.machines.application.dto.request.UpdateMachineRequest;
import com.pey.api.features.machines.application.usecases.ActivateMachine;
import com.pey.api.features.machines.application.usecases.CreateMachine;
import com.pey.api.features.machines.application.usecases.DeactivateMachine;
import com.pey.api.features.machines.application.usecases.GetMachine;
import com.pey.api.features.machines.application.usecases.GetMachineEvents;
import com.pey.api.features.machines.application.usecases.GetMyMachines;
import com.pey.api.features.machines.application.usecases.RotateMachineKey;
import com.pey.api.features.machines.application.usecases.UpdateMachine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class MachineController {

    private final CreateMachine createMachine;
    private final GetMyMachines getMyMachines;
    private final GetMachine getMachine;
    private final UpdateMachine updateMachine;
    private final ActivateMachine activateMachine;
    private final DeactivateMachine deactivateMachine;
    private final RotateMachineKey rotateMachineKey;
    private final GetMachineEvents getMachineEvents;
    private final RequestReader reader;

    public ServerResponse create(ServerRequest request) throws Exception {
        CreateMachineRequest body = reader.body(request, CreateMachineRequest.class);
        return ServerResponse.status(HttpStatus.CREATED).body(createMachine.execute(reader.userId(request), body));
    }

    public ServerResponse getMine(ServerRequest request) {
        return ServerResponse.ok().body(getMyMachines.execute(reader.userId(request)));
    }

    public ServerResponse getById(ServerRequest request) {
        return ServerResponse.ok().body(getMachine.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse update(ServerRequest request) throws Exception {
        UpdateMachineRequest body = reader.body(request, UpdateMachineRequest.class);
        return ServerResponse.ok()
                .body(updateMachine.execute(reader.userId(request), reader.pathId(request, "id"), body));
    }

    public ServerResponse activate(ServerRequest request) {
        return ServerResponse.ok().body(activateMachine.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse deactivate(ServerRequest request) {
        return ServerResponse.ok()
                .body(deactivateMachine.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse rotateKey(ServerRequest request) {
        return ServerResponse.ok().body(rotateMachineKey.execute(reader.userId(request), reader.pathId(request, "id")));
    }

    public ServerResponse events(ServerRequest request) {
        return ServerResponse.ok().body(getMachineEvents.execute(reader.userId(request), reader.pathId(request, "id")));
    }
}
