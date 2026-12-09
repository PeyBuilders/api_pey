package com.pey.api.features.dashboard.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.dashboard.application.dto.request.AddMachineViewerRequest;
import com.pey.api.features.dashboard.application.usecases.AddMachineViewer;
import com.pey.api.features.dashboard.application.usecases.GetMachineViewers;
import com.pey.api.features.dashboard.application.usecases.RemoveMachineViewer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class MachineViewerController {

    private final AddMachineViewer addMachineViewer;
    private final RemoveMachineViewer removeMachineViewer;
    private final GetMachineViewers getMachineViewers;
    private final RequestReader reader;

    public ServerResponse list(ServerRequest request) {
        return ServerResponse.ok().body(getMachineViewers.execute(reader.userId(request), machineId(request)));
    }

    public ServerResponse add(ServerRequest request) throws Exception {
        AddMachineViewerRequest body = reader.body(request, AddMachineViewerRequest.class);
        return ServerResponse.status(HttpStatus.CREATED)
                .body(addMachineViewer.execute(reader.userId(request), machineId(request), body));
    }

    public ServerResponse remove(ServerRequest request) {
        removeMachineViewer.execute(reader.userId(request), machineId(request), reader.pathId(request, "userId"));
        return ServerResponse.noContent().build();
    }

    private Long machineId(ServerRequest request) {
        return reader.pathId(request, "machineId");
    }
}
