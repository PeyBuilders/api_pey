package com.pey.api.features.lanes.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.lanes.application.dto.request.AssignLaneProductRequest;
import com.pey.api.features.lanes.application.dto.request.CreateLaneRequest;
import com.pey.api.features.lanes.application.dto.request.UpdateLaneRequest;
import com.pey.api.features.lanes.application.usecases.AssignLaneProduct;
import com.pey.api.features.lanes.application.usecases.ClearLaneProduct;
import com.pey.api.features.lanes.application.usecases.CreateLane;
import com.pey.api.features.lanes.application.usecases.DeleteLane;
import com.pey.api.features.lanes.application.usecases.DisableLane;
import com.pey.api.features.lanes.application.usecases.EnableLane;
import com.pey.api.features.lanes.application.usecases.GetMachineLanes;
import com.pey.api.features.lanes.application.usecases.UpdateLane;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class LaneController {

    private final CreateLane createLane;
    private final GetMachineLanes getMachineLanes;
    private final UpdateLane updateLane;
    private final AssignLaneProduct assignLaneProduct;
    private final ClearLaneProduct clearLaneProduct;
    private final EnableLane enableLane;
    private final DisableLane disableLane;
    private final DeleteLane deleteLane;
    private final RequestReader reader;

    public ServerResponse create(ServerRequest request) throws Exception {
        CreateLaneRequest body = reader.body(request, CreateLaneRequest.class);
        return ServerResponse.status(HttpStatus.CREATED)
                .body(createLane.execute(reader.userId(request), machineId(request), body));
    }

    public ServerResponse list(ServerRequest request) {
        return ServerResponse.ok().body(getMachineLanes.execute(reader.userId(request), machineId(request)));
    }

    public ServerResponse update(ServerRequest request) throws Exception {
        UpdateLaneRequest body = reader.body(request, UpdateLaneRequest.class);
        return ServerResponse.ok()
                .body(updateLane.execute(reader.userId(request), machineId(request), laneId(request), body));
    }

    public ServerResponse assignProduct(ServerRequest request) throws Exception {
        AssignLaneProductRequest body = reader.body(request, AssignLaneProductRequest.class);
        return ServerResponse.ok()
                .body(assignLaneProduct.execute(reader.userId(request), machineId(request), laneId(request), body));
    }

    public ServerResponse clearProduct(ServerRequest request) {
        return ServerResponse.ok()
                .body(clearLaneProduct.execute(reader.userId(request), machineId(request), laneId(request)));
    }

    public ServerResponse enable(ServerRequest request) {
        return ServerResponse.ok().body(enableLane.execute(reader.userId(request), machineId(request), laneId(request)));
    }

    public ServerResponse disable(ServerRequest request) {
        return ServerResponse.ok()
                .body(disableLane.execute(reader.userId(request), machineId(request), laneId(request)));
    }

    public ServerResponse delete(ServerRequest request) {
        deleteLane.execute(reader.userId(request), machineId(request), laneId(request));
        return ServerResponse.noContent().build();
    }

    private Long machineId(ServerRequest request) {
        return reader.pathId(request, "machineId");
    }

    private Long laneId(ServerRequest request) {
        return reader.pathId(request, "laneId");
    }
}
