package com.pey.api.features.inventory.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.inventory.application.dto.request.RecordStockMovementRequest;
import com.pey.api.features.inventory.application.usecases.GetLaneMovements;
import com.pey.api.features.inventory.application.usecases.GetMachineStock;
import com.pey.api.features.inventory.application.usecases.RecordStockMovement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class InventoryController {

    private final RecordStockMovement recordStockMovement;
    private final GetMachineStock getMachineStock;
    private final GetLaneMovements getLaneMovements;
    private final RequestReader reader;

    public ServerResponse stock(ServerRequest request) {
        return ServerResponse.ok().body(getMachineStock.execute(reader.userId(request), machineId(request)));
    }

    public ServerResponse recordMovement(ServerRequest request) throws Exception {
        RecordStockMovementRequest body = reader.body(request, RecordStockMovementRequest.class);
        return ServerResponse.status(HttpStatus.CREATED)
                .body(recordStockMovement.execute(reader.userId(request), machineId(request), laneId(request), body));
    }

    public ServerResponse movements(ServerRequest request) {
        return ServerResponse.ok()
                .body(getLaneMovements.execute(reader.userId(request), machineId(request), laneId(request)));
    }

    private Long machineId(ServerRequest request) {
        return reader.pathId(request, "machineId");
    }

    private Long laneId(ServerRequest request) {
        return reader.pathId(request, "laneId");
    }
}
